package com.medcart.product.service;

import com.medcart.product.dto.ProductRequest;
import com.medcart.product.dto.ProductResponse;
import com.medcart.product.exception.DuplicateResourceException;
import com.medcart.product.exception.ResourceNotFoundException;
import com.medcart.product.model.Category;
import com.medcart.product.model.Product;
import com.medcart.product.repository.ProductRepository;
import com.medcart.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .skuCode("MED-PARA-500")
                .name("Paracetamol 500mg Tablets")
                .description("Fever reducer and pain relief")
                .category(Category.PAIN_AND_FEVER)
                .price(new BigDecimal("1.99"))
                .unit("strip")
                .active(true)
                .build();

        productRequest = ProductRequest.builder()
                .skuCode("MED-PARA-500")
                .name("Paracetamol 500mg Tablets")
                .description("Fever reducer and pain relief")
                .category(Category.PAIN_AND_FEVER)
                .price(new BigDecimal("1.99"))
                .unit("strip")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Should successfully create a product when SKU is unique")
    void shouldCreateProduct() {
        when(productRepository.existsBySkuCode("MED-PARA-500")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse response = productService.createProduct(productRequest);

        assertThat(response).isNotNull();
        assertThat(response.getSkuCode()).isEqualTo("MED-PARA-500");
        assertThat(response.getName()).isEqualTo("Paracetamol 500mg Tablets");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when creating with an existing SKU")
    void shouldThrowWhenDuplicateSku() {
        when(productRepository.existsBySkuCode("MED-PARA-500")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(productRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    @DisplayName("Should retrieve product by SKU code")
    void shouldGetProductBySkuCode() {
        when(productRepository.findBySkuCode("MED-PARA-500")).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductBySkuCode("MED-PARA-500");

        assertThat(response).isNotNull();
        assertThat(response.getSkuCode()).isEqualTo("MED-PARA-500");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product SKU is not found")
    void shouldThrowWhenSkuNotFound() {
        when(productRepository.findBySkuCode("NON-EXISTENT")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductBySkuCode("NON-EXISTENT"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    @DisplayName("Should return list of products by category")
    void shouldGetProductsByCategory() {
        when(productRepository.findByCategory(Category.PAIN_AND_FEVER)).thenReturn(List.of(product));

        List<ProductResponse> responses = productService.getProductsByCategory(Category.PAIN_AND_FEVER);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getCategory()).isEqualTo(Category.PAIN_AND_FEVER);
    }
}
