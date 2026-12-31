package com.medcart.product.repository;

import com.medcart.product.model.Category;
import com.medcart.product.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySkuCode(String skuCode);

    boolean existsBySkuCode(String skuCode);

    List<Product> findByCategory(Category category);

    List<Product> findByNameContainingIgnoreCase(String keyword);
}
