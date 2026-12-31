package com.medcart.product.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medcart.product.dto.ProductRequest;
import com.medcart.product.dto.ProductResponse;
import com.medcart.product.model.Category;
import com.medcart.product.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    @DisplayName("POST /api/products - Should create product and return 201 Created")
    void shouldCreateProduct() throws Exception {
        ProductRequest request = ProductRequest.builder()
                .skuCode("MED-PARA-500")
                .name("Paracetamol 500mg Tablets")
                .category(Category.PAIN_AND_FEVER)
                .price(new BigDecimal("1.99"))
                .unit("strip")
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .skuCode("MED-PARA-500")
                .name("Paracetamol 500mg Tablets")
                .category(Category.PAIN_AND_FEVER)
                .price(new BigDecimal("1.99"))
                .unit("strip")
                .active(true)
                .build();

        when(productService.createProduct(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.skuCode").value("MED-PARA-500"))
                .andExpect(jsonPath("$.name").value("Paracetamol 500mg Tablets"))
                .andExpect(jsonPath("$.price").value(1.99));
    }

    @Test
    @DisplayName("POST /api/products - Should fail validation if required fields are missing")
    void shouldFailValidationWhenFieldsMissing() throws Exception {
        ProductRequest invalidRequest = ProductRequest.builder()
                .name("") // blank name
                .build();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    @DisplayName("GET /api/products - Should return all products")
    void shouldReturnAllProducts() throws Exception {
        ProductResponse p1 = ProductResponse.builder()
                .id(1L)
                .skuCode("MED-CETIRIZINE-10")
                .name("Cetirizine 10mg")
                .category(Category.COLD_AND_ALLERGY)
                .price(new BigDecimal("2.29"))
                .unit("strip")
                .build();

        when(productService.getAllProducts()).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].skuCode").value("MED-CETIRIZINE-10"));
    }
}
