package com.medcart.order.service.impl;

import com.medcart.order.client.InventoryClient;
import com.medcart.order.client.InventoryResponse;
import com.medcart.order.client.StockDeductRequest;
import com.medcart.order.config.KafkaTopicConfig;
import com.medcart.order.dto.OrderItemRequest;
import com.medcart.order.dto.OrderItemResponse;
import com.medcart.order.dto.OrderRequest;
import com.medcart.order.dto.OrderResponse;
import com.medcart.order.event.OrderItemEvent;
import com.medcart.order.event.OrderPlacedEvent;
import com.medcart.order.exception.InventoryServiceException;
import com.medcart.order.exception.OrderNotFoundException;
import com.medcart.order.exception.OutOfStockException;
import com.medcart.order.model.Order;
import com.medcart.order.model.OrderItem;
import com.medcart.order.model.OrderStatus;
import com.medcart.order.repository.OrderRepository;
import com.medcart.order.service.OrderService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @Override
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Processing order placement for customer: {}", request.customerEmail());

        List<String> skuCodes = request.items().stream()
                .map(OrderItemRequest::skuCode)
                .distinct()
                .toList();

        // 1. SYNCHRONOUS INTER-SERVICE CALL: Query Inventory Service
        log.info("Sending OpenFeign request to inventory-service for SKUs: {}", skuCodes);
        List<InventoryResponse> inventoryResponses;
        try {
            inventoryResponses = inventoryClient.checkStockBatch(skuCodes);
        } catch (FeignException ex) {
            log.error("Failed to connect to inventory-service: {}", ex.getMessage());
            throw new InventoryServiceException("Unable to contact inventory-service: " + ex.getMessage(), ex);
        }

        Map<String, InventoryResponse> inventoryMap = inventoryResponses.stream()
                .collect(Collectors.toMap(InventoryResponse::skuCode, resp -> resp));

        // 2. Validate availability and sufficient quantity for every item
        for (OrderItemRequest item : request.items()) {
            InventoryResponse stock = inventoryMap.get(item.skuCode());
            if (stock == null) {
                log.warn("SKU {} not found in inventory catalog", item.skuCode());
                throw new OutOfStockException("Item with SKU '" + item.skuCode() + "' does not exist in inventory.");
            }
            if (!stock.inStock() || stock.availableQuantity() < item.quantity()) {
                log.warn("Insufficient stock for SKU {}. Requested: {}, Available: {}",
                        item.skuCode(), item.quantity(), stock.availableQuantity());
                throw new OutOfStockException("Item '" + item.skuCode() + "' is out of stock. Requested: "
                        + item.quantity() + ", Available: " + stock.availableQuantity());
            }
        }

        // 3. SYNCHRONOUS INTER-SERVICE CALL: Deduct Stock for each line item
        for (OrderItemRequest item : request.items()) {
            log.info("Sending OpenFeign deduct request to inventory-service: SKU={}, Qty={}",
                    item.skuCode(), item.quantity());
            inventoryClient.deductStock(item.skuCode(), new StockDeductRequest(item.quantity()));
        }

        // 4. Build and persist Order
        String orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .customerEmail(request.customerEmail())
                .status(OrderStatus.CONFIRMED)
                .build();

        for (OrderItemRequest itemReq : request.items()) {
            BigDecimal subtotal = itemReq.price().multiply(BigDecimal.valueOf(itemReq.quantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = OrderItem.builder()
                    .skuCode(itemReq.skuCode())
                    .price(itemReq.price())
                    .quantity(itemReq.quantity())
                    .build();
            order.addOrderItem(orderItem);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        log.info("Order successfully confirmed and saved: id={}, orderNumber={}, total={}",
                savedOrder.getId(), savedOrder.getOrderNumber(), savedOrder.getTotalAmount());

        // 5. ASYNCHRONOUS EVENT-DRIVEN PUBLISHING: Publish OrderPlacedEvent to Kafka
        List<OrderItemEvent> eventItems = savedOrder.getOrderItems().stream()
                .map(item -> new OrderItemEvent(item.getSkuCode(), item.getPrice(), item.getQuantity()))
                .toList();

        OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getOrderNumber(),
                savedOrder.getCustomerEmail(),
                savedOrder.getStatus(),
                savedOrder.getTotalAmount(),
                eventItems,
                savedOrder.getCreatedAt()
        );

        log.info("Publishing OrderPlacedEvent to Kafka topic '{}' for order {}",
                KafkaTopicConfig.ORDER_PLACED_TOPIC, savedOrder.getOrderNumber());

        kafkaTemplate.send(KafkaTopicConfig.ORDER_PLACED_TOPIC, savedOrder.getOrderNumber(), orderPlacedEvent)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        long offset = (result != null && result.getRecordMetadata() != null)
                                ? result.getRecordMetadata().offset()
                                : 0L;
                        log.info("Successfully published OrderPlacedEvent for order {} to Kafka [offset: {}]",
                                savedOrder.getOrderNumber(),
                                offset);
                    } else {
                        log.error("Failed to publish OrderPlacedEvent for order {}: {}",
                                savedOrder.getOrderNumber(),
                                ex.getMessage());
                    }
                });

        return mapToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with order number: " + orderNumber));
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getSkuCode(),
                        item.getPrice(),
                        item.getQuantity(),
                        item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerEmail(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses,
                order.getCreatedAt()
        );
    }
}
