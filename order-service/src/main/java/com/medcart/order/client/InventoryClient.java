package com.medcart.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "inventory-service", url = "${application.config.inventory-url:}")
public interface InventoryClient {

    @GetMapping("/api/inventory/{skuCode}")
    InventoryResponse isInStock(@PathVariable("skuCode") String skuCode);

    @GetMapping("/api/inventory")
    List<InventoryResponse> checkStockBatch(@RequestParam("skuCode") List<String> skuCodes);

    @PostMapping("/api/inventory/{skuCode}/deduct")
    InventoryResponse deductStock(
            @PathVariable("skuCode") String skuCode,
            @RequestBody StockDeductRequest request
    );
}
