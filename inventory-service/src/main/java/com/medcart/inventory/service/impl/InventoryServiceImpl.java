package com.medcart.inventory.service.impl;

import com.medcart.inventory.dto.InventoryResponse;
import com.medcart.inventory.exception.InsufficientStockException;
import com.medcart.inventory.exception.InventoryNotFoundException;
import com.medcart.inventory.model.Inventory;
import com.medcart.inventory.repository.InventoryRepository;
import com.medcart.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse isInStock(String skuCode) {
        log.info("Checking stock for SKU: {}", skuCode);
        Inventory inventory = inventoryRepository.findBySkuCode(skuCode)
                .orElseThrow(() -> new InventoryNotFoundException("SKU not found in inventory: " + skuCode));

        return InventoryResponse.builder()
                .skuCode(inventory.getSkuCode())
                .isInStock(inventory.getQuantity() > 0)
                .availableQuantity(inventory.getQuantity())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> checkStockBatch(List<String> skuCodes) {
        log.info("Checking batch stock for {} SKUs: {}", skuCodes.size(), skuCodes);
        List<Inventory> foundInventories = inventoryRepository.findBySkuCodeIn(skuCodes);

        Map<String, Inventory> inventoryMap = foundInventories.stream()
                .collect(Collectors.toMap(Inventory::getSkuCode, inv -> inv));

        return skuCodes.stream().map(sku -> {
            Inventory inv = inventoryMap.get(sku);
            if (inv != null) {
                return InventoryResponse.builder()
                        .skuCode(sku)
                        .isInStock(inv.getQuantity() > 0)
                        .availableQuantity(inv.getQuantity())
                        .build();
            } else {
                return InventoryResponse.builder()
                        .skuCode(sku)
                        .isInStock(false)
                        .availableQuantity(0)
                        .build();
            }
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(inv -> InventoryResponse.builder()
                        .skuCode(inv.getSkuCode())
                        .isInStock(inv.getQuantity() > 0)
                        .availableQuantity(inv.getQuantity())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public InventoryResponse updateStock(String skuCode, int newQuantity) {
        log.info("Updating stock for SKU: {} to {}", skuCode, newQuantity);
        Inventory inventory = inventoryRepository.findBySkuCode(skuCode)
                .orElseGet(() -> Inventory.builder()
                        .skuCode(skuCode)
                        .quantity(0)
                        .build());

        inventory.setQuantity(newQuantity);
        Inventory saved = inventoryRepository.save(inventory);

        return InventoryResponse.builder()
                .skuCode(saved.getSkuCode())
                .isInStock(saved.getQuantity() > 0)
                .availableQuantity(saved.getQuantity())
                .build();
    }

    @Override
    @Transactional
    public InventoryResponse deductStock(String skuCode, int deductQuantity) {
        log.info("Deducting {} units from SKU: {}", deductQuantity, skuCode);
        Inventory inventory = inventoryRepository.findBySkuCode(skuCode)
                .orElseThrow(() -> new InventoryNotFoundException("SKU not found in inventory: " + skuCode));

        if (inventory.getQuantity() < deductQuantity) {
            throw new InsufficientStockException(String.format(
                    "Insufficient stock for SKU '%s'. Requested: %d, Available: %d",
                    skuCode, deductQuantity, inventory.getQuantity()));
        }

        inventory.setQuantity(inventory.getQuantity() - deductQuantity);
        Inventory updated = inventoryRepository.save(inventory);

        log.info("Remaining stock for SKU {}: {}", skuCode, updated.getQuantity());
        return InventoryResponse.builder()
                .skuCode(updated.getSkuCode())
                .isInStock(updated.getQuantity() > 0)
                .availableQuantity(updated.getQuantity())
                .build();
    }
}
