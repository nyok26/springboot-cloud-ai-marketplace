package com.cloudmarketplace.catalog_service.service;

import com.cloudmarketplace.catalog_service.entity.Product;
import com.cloudmarketplace.catalog_service.enums.ProductStatus;
import com.cloudmarketplace.catalog_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    
    public Product createProduct(Product product) {
        
        if (productRepository.existsBySku(product.getSku())) {
            throw new RuntimeException("SKU sudah terdaftar: " + product.getSku());
        }
        
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Harga produk harus lebih besar dari 0");
        }
        
        if (product.getStock() == null || product.getStock() < 0) {
            throw new RuntimeException("Stok tidak boleh negatif");
        }
        
        
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produk dengan ID " + id + " tidak ditemukan"));
    }
    
    public Product updateStock(Long id, Integer newStock) {
        Product product = getProductById(id); 
        
        if (newStock < 0) {
            throw new RuntimeException("Stok tidak boleh negatif");
        }
        
        product.setStock(newStock);
        return productRepository.save(product);
    }
    
    public Product updateStatus(Long id, ProductStatus newStatus) {
        Product product = getProductById(id);
        product.setStatus(newStatus);
        return productRepository.save(product);
    }
}