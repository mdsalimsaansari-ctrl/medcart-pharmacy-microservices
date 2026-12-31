package com.medcart.product.service;

import com.medcart.product.dto.ProductRequest;
import com.medcart.product.dto.ProductResponse;
import com.medcart.product.model.Category;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse getProductBySkuCode(String skuCode);

    List<ProductResponse> getProductsByCategory(Category category);

    List<ProductResponse> searchProducts(String keyword);

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deleteProduct(Long id);
}
