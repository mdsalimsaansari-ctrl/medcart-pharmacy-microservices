package com.medcart.inventory.service;

import com.medcart.inventory.dto.InventoryResponse;
import com.medcart.inventory.exception.InsufficientStockException;
import com.medcart.inventory.exception.InventoryNotFoundException;
import com.medcart.inventory.model.Inventory;
import com.medcart.inventory.repository.InventoryRepository;
import com.medcart.inventory.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Inventory inventory;

    @BeforeEach
    void setUp() {
        inventory = Inventory.builder()
                .id(1L)
                .skuCode("MED-PARACETAMOL-500")
                .quantity(20)
                .build();
    }

    @Test
    @DisplayName("Should return in-stock response when SKU has quantity > 0")
    void shouldReturnInStockWhenQuantityPositive() {
        when(inventoryRepository.findBySkuCode("MED-PARACETAMOL-500")).thenReturn(Optional.of(inventory));

        InventoryResponse response = inventoryService.isInStock("MED-PARACETAMOL-500");

        assertThat(response).isNotNull();
        assertThat(response.getSkuCode()).isEqualTo("MED-PARACETAMOL-500");
        assertThat(response.isInStock()).isTrue();
        assertThat(response.getAvailableQuantity()).isEqualTo(20);
    }

    @Test
    @DisplayName("Should throw InventoryNotFoundException when SKU does not exist")
    void shouldThrowWhenSkuNotFound() {
        when(inventoryRepository.findBySkuCode("NON-EXISTENT")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.isInStock("NON-EXISTENT"))
                .isInstanceOf(InventoryNotFoundException.class)
                .hasMessageContaining("SKU not found");
    }

    @Test
    @DisplayName("Should return batch inventory statuses correctly")
    void shouldCheckStockBatch() {
        Inventory inv2 = Inventory.builder().id(2L).skuCode("MED-AMOXICILLIN-500").quantity(0).build();
        when(inventoryRepository.findBySkuCodeIn(List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500", "UNKNOWN-SKU")))
                .thenReturn(List.of(inventory, inv2));

        List<InventoryResponse> responses = inventoryService.checkStockBatch(
                List.of("MED-PARACETAMOL-500", "MED-AMOXICILLIN-500", "UNKNOWN-SKU"));

        assertThat(responses).hasSize(3);

        // Apple is in stock (20)
        assertThat(responses.get(0).getSkuCode()).isEqualTo("MED-PARACETAMOL-500");
        assertThat(responses.get(0).isInStock()).isTrue();

        // Milk is out of stock (0)
        assertThat(responses.get(1).getSkuCode()).isEqualTo("MED-AMOXICILLIN-500");
        assertThat(responses.get(1).isInStock()).isFalse();

        // Unknown SKU is reported out of stock (0)
        assertThat(responses.get(2).getSkuCode()).isEqualTo("UNKNOWN-SKU");
        assertThat(responses.get(2).isInStock()).isFalse();
    }

    @Test
    @DisplayName("Should deduct stock successfully when sufficient quantity available")
    void shouldDeductStockSuccessfully() {
        when(inventoryRepository.findBySkuCode("MED-PARACETAMOL-500")).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(inventory);

        InventoryResponse response = inventoryService.deductStock("MED-PARACETAMOL-500", 5);

        assertThat(response).isNotNull();
        assertThat(inventory.getQuantity()).isEqualTo(15);
        verify(inventoryRepository).save(inventory);
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when requested deduction exceeds available stock")
    void shouldThrowWhenInsufficientStock() {
        when(inventoryRepository.findBySkuCode("MED-PARACETAMOL-500")).thenReturn(Optional.of(inventory));

        assertThatThrownBy(() -> inventoryService.deductStock("MED-PARACETAMOL-500", 50))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }
}
