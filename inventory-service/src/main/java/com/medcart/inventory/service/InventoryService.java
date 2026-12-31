package com.medcart.inventory.service;

import com.medcart.inventory.dto.InventoryResponse;

import java.util.List;

public interface InventoryService {

    InventoryResponse isInStock(String skuCode);

    List<InventoryResponse> checkStockBatch(List<String> skuCodes);

    List<InventoryResponse> getAllInventory();

    InventoryResponse updateStock(String skuCode, int newQuantity);

    InventoryResponse deductStock(String skuCode, int deductQuantity);
}
