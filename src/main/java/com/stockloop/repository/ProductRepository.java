package com.stockloop.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.stockloop.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByBarcode(String barcode);

    Optional<Product> findByProductNameIgnoreCaseAndBrandIgnoreCase(
        String productName, String brand
    );
}