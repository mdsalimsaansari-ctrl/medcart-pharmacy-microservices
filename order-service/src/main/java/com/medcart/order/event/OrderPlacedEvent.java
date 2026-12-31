package com.medcart.order.event;

import com.medcart.order.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderPlacedEvent(
        Long orderId,
        String orderNumber,
        String customerEmail,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemEvent> items,
        LocalDateTime createdAt
) {
}
