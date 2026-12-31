package com.medcart.order.client;

public record InventoryResponse(
        String skuCode,
        Integer availableQuantity,
        boolean inStock
) {
}
