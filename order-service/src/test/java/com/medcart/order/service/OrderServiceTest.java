package com.medcart.order.service;

import com.medcart.order.client.InventoryClient;
import com.medcart.order.client.InventoryResponse;
import com.medcart.order.client.StockDeductRequest;
import com.medcart.order.config.KafkaTopicConfig;
import com.medcart.order.dto.OrderItemRequest;
import com.medcart.order.dto.OrderRequest;
import com.medcart.order.dto.OrderResponse;
import com.medcart.order.event.OrderPlacedEvent;
import com.medcart.order.exception.OutOfStockException;
import com.medcart.order.model.Order;
import com.medcart.order.model.OrderStatus;
import com.medcart.order.repository.OrderRepository;
import com.medcart.order.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @Mock
    private KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;

    @InjectMocks
    private OrderServiceImpl orderService;

    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        orderRequest = new OrderRequest(
                "john.doe@example.com",
                List.of(
                        new OrderItemRequest("MED-PARACETAMOL-500", new BigDecimal("2.99"), 2),
                        new OrderItemRequest("MED-AMOXICILLIN-500", new BigDecimal("3.49"), 1)
                )
        );
    }

    @Test
    @DisplayName("Should successfully place order when all items are in stock and publish Kafka event")
    void placeOrder_Success() {
        // Mock inventory stock check
        when(inventoryClient.checkStockBatch(List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500")))
                .thenReturn(List.of(
                        new InventoryResponse("MED-PARACETAMOL-500", 100, true),
                        new InventoryResponse("MED-AMOXICILLIN-500", 40, true)
                ));

        // Mock saved order in repository
        Order mockOrder = Order.builder()
                .id(1L)
                .orderNumber("ORD-12345678")
                .customerEmail("john.doe@example.com")
                .status(OrderStatus.CONFIRMED)
                .totalAmount(new BigDecimal("9.47"))
                .createdAt(LocalDateTime.now())
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(mockOrder);
        when(kafkaTemplate.send(eq(KafkaTopicConfig.ORDER_PLACED_TOPIC), eq("ORD-12345678"), any(OrderPlacedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        OrderResponse response = orderService.placeOrder(orderRequest);

        assertThat(response).isNotNull();
        assertThat(response.orderNumber()).isEqualTo("ORD-12345678");
        assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);

        // Verify Feign client was called to check stock
        verify(inventoryClient).checkStockBatch(List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500"));

        // Verify Feign client deducted stock for each item
        verify(inventoryClient).deductStock(eq("MED-PARACETAMOL-500"), eq(new StockDeductRequest(2)));
        verify(inventoryClient).deductStock(eq("MED-AMOXICILLIN-500"), eq(new StockDeductRequest(1)));

        // Verify order was saved
        verify(orderRepository).save(any(Order.class));

        // Verify Kafka event was published
        verify(kafkaTemplate).send(eq(KafkaTopicConfig.ORDER_PLACED_TOPIC), eq("ORD-12345678"), any(OrderPlacedEvent.class));
    }

    @Test
    @DisplayName("Should throw OutOfStockException and NOT deduct stock when quantity is insufficient")
    void placeOrder_InsufficientStock() {
        // Only 1 apple available, but 2 requested
        when(inventoryClient.checkStockBatch(List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500")))
                .thenReturn(List.of(
                        new InventoryResponse("MED-PARACETAMOL-500", 1, true),
                        new InventoryResponse("MED-AMOXICILLIN-500", 40, true)
                ));

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(OutOfStockException.class)
                .hasMessageContaining("Item 'MED-PARACETAMOL-500' is out of stock");

        // Verify stock deduction was NEVER called
        verify(inventoryClient, never()).deductStock(any(), any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw OutOfStockException when item does not exist in inventory")
    void placeOrder_ItemNotInInventory() {
        when(inventoryClient.checkStockBatch(List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500")))
                .thenReturn(List.of(
                        new InventoryResponse("MED-PARACETAMOL-500", 100, true)
                        // MED-AMOXICILLIN-500 is missing
                ));

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(OutOfStockException.class)
                .hasMessageContaining("does not exist in inventory");

        verify(inventoryClient, never()).deductStock(any(), any());
        verify(orderRepository, never()).save(any());
    }
}
