package com.medcart.inventory.controller;

import com.medcart.inventory.dto.InventoryResponse;
import com.medcart.inventory.service.InventoryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @Test
    @DisplayName("GET /api/inventory/{skuCode} - Should return stock status for single SKU")
    void shouldReturnStockStatus() throws Exception {
        InventoryResponse response = InventoryResponse.builder()
                .skuCode("MED-PARACETAMOL-500")
                .isInStock(true)
                .availableQuantity(100)
                .build();

        when(inventoryService.isInStock("MED-PARACETAMOL-500")).thenReturn(response);

        mockMvc.perform(get("/api/inventory/MED-PARACETAMOL-500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skuCode").value("MED-PARACETAMOL-500"))
                .andExpect(jsonPath("$.inStock").value(true))
                .andExpect(jsonPath("$.availableQuantity").value(100));
    }

    @Test
    @DisplayName("GET /api/inventory?skuCode=A&skuCode=B - Should return batch stock status")
    void shouldReturnBatchStockStatus() throws Exception {
        List<InventoryResponse> responses = List.of(
                InventoryResponse.builder().skuCode("SKU-1").isInStock(true).availableQuantity(10).build(),
                InventoryResponse.builder().skuCode("SKU-2").isInStock(false).availableQuantity(0).build()
        );

        when(inventoryService.checkStockBatch(List.of("SKU-1", "SKU-2"))).thenReturn(responses);

        mockMvc.perform(get("/api/inventory")
                        .param("skuCode", "SKU-1")
                        .param("skuCode", "SKU-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].skuCode").value("SKU-1"))
                .andExpect(jsonPath("$[0].inStock").value(true))
                .andExpect(jsonPath("$[1].skuCode").value("SKU-2"))
                .andExpect(jsonPath("$[1].inStock").value(false));
    }
}
