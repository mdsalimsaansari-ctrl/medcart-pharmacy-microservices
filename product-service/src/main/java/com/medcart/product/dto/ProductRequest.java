package com.medcart.product.dto;

import com.medcart.product.model.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    @NotBlank(message = "SKU code cannot be blank")
    @Size(min = 3, max = 50, message = "SKU code must be between 3 and 50 characters")
    private String skuCode;

    @NotBlank(message = "Product name cannot be blank")
    @Size(min = 2, max = 150, message = "Product name must be between 2 and 150 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Category must be specified")
    private Category category;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0.00")
    private BigDecimal price;

    @NotBlank(message = "Unit cannot be blank (e.g., kg, liter, pack, piece)")
    private String unit;

    private String imageUrl;

    @Builder.Default
    private Boolean active = true;
}
