package com.medcart.inventory.config;

import com.medcart.inventory.model.Inventory;
import com.medcart.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final InventoryRepository inventoryRepository;

    @Override
    public void run(String... args) {
        if (inventoryRepository.count() == 0) {
            log.info("Seeding initial MedCart Pharmacy inventory data...");

            List<Inventory> initialInventory = List.of(
                    Inventory.builder().skuCode("MED-PARACETAMOL-500").quantity(120).build(),
                    Inventory.builder().skuCode("MED-IBUPROFEN-400").quantity(85).build(),
                    Inventory.builder().skuCode("MED-AMOXICILLIN-500").quantity(40).build(),
                    Inventory.builder().skuCode("MED-CETIRIZINE-10").quantity(95).build(),
                    Inventory.builder().skuCode("MED-VITAMIND3-60K").quantity(14).build(),
                    Inventory.builder().skuCode("MED-METFORMIN-500").quantity(60).build(),
                    Inventory.builder().skuCode("DEV-THERMOMETER-DIG").quantity(18).build(),
                    Inventory.builder().skuCode("FA-ANTISEPTIC-100ML").quantity(55).build(),
                    Inventory.builder().skuCode("OUT-OF-STOCK-ITEM").quantity(0).build()
            );

            inventoryRepository.saveAll(initialInventory);
            log.info("Successfully seeded {} pharmacy inventory items.", initialInventory.size());
        }
    }
}
