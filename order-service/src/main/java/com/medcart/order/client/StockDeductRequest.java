package com.medcart.order.client;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockDeductRequest(
        @NotNull(message = "Deduct quantity is required")
        @Positive(message = "Deduct quantity must be greater than zero")
        Integer quantity
) {
}
