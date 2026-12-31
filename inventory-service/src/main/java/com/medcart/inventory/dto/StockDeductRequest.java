package com.medcart.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockDeductRequest {

    @NotNull(message = "Deduct quantity is required")
    @Positive(message = "Deduct quantity must be greater than zero")
    private Integer quantity;
}
