package com.medcart.order.event;

import java.math.BigDecimal;

public record OrderItemEvent(
        String skuCode,
        BigDecimal price,
        Integer quantity
) {
}
