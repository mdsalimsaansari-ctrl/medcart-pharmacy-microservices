package com.medcart.product.config;

import com.medcart.product.model.Category;
import com.medcart.product.model.Product;
import com.medcart.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            log.info("Seeding initial MedCart Pharmacy catalog data...");

            List<Product> initialProducts = List.of(
                    Product.builder()
                            .skuCode("MED-PARACETAMOL-500")
                            .name("Paracetamol 500mg Tablets")
                            .description("Effective fever reducer and mild-to-moderate pain relief (strip of 15 tablets).")
                            .category(Category.PAIN_AND_FEVER)
                            .price(new BigDecimal("1.99"))
                            .unit("strip")
                            .imageUrl("https://images.unsplash.com/photo-1584308666744-24d5c474f2ae")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("MED-IBUPROFEN-400")
                            .name("Ibuprofen 400mg Tablets")
                            .description("Anti-inflammatory pain relief for headaches, body aches, and joint discomfort (strip of 10).")
                            .category(Category.PAIN_AND_FEVER)
                            .price(new BigDecimal("2.49"))
                            .unit("strip")
                            .imageUrl("https://images.unsplash.com/photo-1471864190281-a93a3070b6de")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("MED-AMOXICILLIN-500")
                            .name("Amoxicillin 500mg Capsules (Rx)")
                            .description("Broad-spectrum prescription antibiotic — use strictly as directed by a licensed physician.")
                            .category(Category.ANTIBIOTICS_AND_RX)
                            .price(new BigDecimal("6.49"))
                            .unit("strip")
                            .imageUrl("https://images.unsplash.com/photo-1587854692152-cbe660dbde88")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("MED-CETIRIZINE-10")
                            .name("Cetirizine 10mg Allergy Relief")
                            .description("Non-drowsy antihistamine for sneezing, runny nose, and seasonal allergies (strip of 10).")
                            .category(Category.COLD_AND_ALLERGY)
                            .price(new BigDecimal("2.29"))
                            .unit("strip")
                            .imageUrl("https://images.unsplash.com/photo-1550572017-edd951b55104")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("MED-VITAMIND3-60K")
                            .name("Vitamin D3 60,000 IU Sachets")
                            .description("Weekly Vitamin D3 supplementation for bone strength and immunity support (pack of 4).")
                            .category(Category.VITAMINS_AND_SUPPLEMENTS)
                            .price(new BigDecimal("4.99"))
                            .unit("pack")
                            .imageUrl("https://images.unsplash.com/photo-1577401239170-897942555fb3")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("MED-METFORMIN-500")
                            .name("Metformin 500mg SR (Rx)")
                            .description("Sustained-release blood glucose management tablets — prescription required.")
                            .category(Category.DIABETES_AND_HEART)
                            .price(new BigDecimal("3.79"))
                            .unit("strip")
                            .imageUrl("https://images.unsplash.com/photo-1576602976047-174e57a47881")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("DEV-THERMOMETER-DIG")
                            .name("Digital Clinical Thermometer")
                            .description("Fast-read waterproof digital thermometer with fever alert and memory recall.")
                            .category(Category.FIRST_AID_AND_DEVICES)
                            .price(new BigDecimal("7.99"))
                            .unit("device")
                            .imageUrl("https://images.unsplash.com/photo-1584036561566-baf8f5f1b144")
                            .active(true)
                            .build(),

                    Product.builder()
                            .skuCode("FA-ANTISEPTIC-100ML")
                            .name("Antiseptic Disinfectant Liquid 100ml")
                            .description("First-aid antiseptic solution for minor cuts, scrapes, and surface hygiene.")
                            .category(Category.FIRST_AID_AND_DEVICES)
                            .price(new BigDecimal("3.29"))
                            .unit("bottle")
                            .imageUrl("https://images.unsplash.com/photo-1607619056574-7b8d3ee536b2")
                            .active(true)
                            .build()
            );

            productRepository.saveAll(initialProducts);
            log.info("Successfully seeded {} pharmacy products into the catalog.", initialProducts.size());
        }
    }
}
