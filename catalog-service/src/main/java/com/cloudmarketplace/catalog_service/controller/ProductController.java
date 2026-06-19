package com.cloudmarketplace.catalog_service.controller;

import com.cloudmarketplace.catalog_service.entity.Product;
import com.cloudmarketplace.catalog_service.enums.ProductStatus;
import com.cloudmarketplace.catalog_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // POST /api/products
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product savedProduct = productService.createProduct(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // GET /api/products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // GET /api/products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // PATCH /api/products/{id}/stock
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> updateStock(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer newStock = request.get("stock");
        return ResponseEntity.ok(productService.updateStock(id, newStock));
    }

    // PATCH /api/products/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Product> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        // Mengubah string dari JSON (misal: "INACTIVE") menjadi Enum ProductStatus
        ProductStatus status = ProductStatus.valueOf(request.get("status").toUpperCase());
        return ResponseEntity.ok(productService.updateStatus(id, status));
    }
}