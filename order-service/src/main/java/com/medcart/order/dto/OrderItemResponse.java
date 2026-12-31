package com.medcart.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String skuCode,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal
) {
}
