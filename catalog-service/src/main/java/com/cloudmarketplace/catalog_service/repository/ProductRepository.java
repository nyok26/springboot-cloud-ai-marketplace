package com.cloudmarketplace.catalog_service.repository;

import com.cloudmarketplace.catalog_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    boolean existsBySku(String sku);

    Optional<Product> findBySku(String sku);
}