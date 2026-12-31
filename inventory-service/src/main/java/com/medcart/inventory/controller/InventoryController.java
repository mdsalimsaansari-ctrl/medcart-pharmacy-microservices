package com.medcart.inventory.controller;

import com.medcart.inventory.dto.InventoryResponse;
import com.medcart.inventory.dto.StockDeductRequest;
import com.medcart.inventory.dto.StockUpdateRequest;
import com.medcart.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Check if a specific SKU is in stock.
     */
    @GetMapping("/{skuCode}")
    public ResponseEntity<InventoryResponse> isInStock(@PathVariable("skuCode") String skuCode) {
        return ResponseEntity.ok(inventoryService.isInStock(skuCode));
    }

    /**
     * Batch stock check endpoint.
     * Supports: GET /api/inventory?skuCode=SKU1&skuCode=SKU2
     */
    @GetMapping
    public ResponseEntity<List<InventoryResponse>> checkBatchStock(
            @RequestParam(name = "skuCode") List<String> skuCodes) {
        return ResponseEntity.ok(inventoryService.checkStockBatch(skuCodes));
    }

    /**
     * Get all inventory items (management / overview).
     */
    @GetMapping("/all")
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    /**
     * Update stock level for a SKU.
     */
    @PutMapping("/{skuCode}/stock")
    public ResponseEntity<InventoryResponse> updateStock(
            @PathVariable("skuCode") String skuCode,
            @Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.updateStock(skuCode, request.getQuantity()));
    }

    /**
     * Deduct stock for a SKU (used when order is placed).
     */
    @PostMapping("/{skuCode}/deduct")
    public ResponseEntity<InventoryResponse> deductStock(
            @PathVariable("skuCode") String skuCode,
            @Valid @RequestBody StockDeductRequest request) {
        return ResponseEntity.ok(inventoryService.deductStock(skuCode, request.getQuantity()));
    }
}
