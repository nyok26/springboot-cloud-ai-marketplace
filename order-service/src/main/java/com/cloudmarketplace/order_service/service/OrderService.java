package com.cloudmarketplace.order_service.service;

import com.cloudmarketplace.order_service.dto.OrderItemRequest;
import com.cloudmarketplace.order_service.dto.OrderRequest;
import com.cloudmarketplace.order_service.dto.ProductResponse;
import com.cloudmarketplace.order_service.entity.Order;
import com.cloudmarketplace.order_service.entity.OrderItem;
import com.cloudmarketplace.order_service.enums.OrderStatus;
import com.cloudmarketplace.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${catalog.service.url:http://localhost:8081/api/products}")
    private String CATALOG_URL;

    @Transactional
    public Order createOrder(OrderRequest request) {
        // Validasi Email
        if (request.getCustomerEmail() == null || !request.getCustomerEmail().contains("@")) {
            throw new RuntimeException("Format email tidak valid");
        }

        // Validasi Item minimal 1
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Pesanan harus memiliki minimal 1 item");
        }

        Order order = new Order();
        order.setCustomerEmail(request.getCustomerEmail());
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            if (itemReq.getQuantity() < 1) {
                throw new RuntimeException("Quantity item minimal 1");
            }

            String productUrl = CATALOG_URL + "/" + itemReq.getProductId();
            ProductResponse product;
            try {
                product = restTemplate.getForObject(productUrl, ProductResponse.class);
            } catch (Exception e) {
                throw new RuntimeException("Gagal menghubungi catalog-service atau produk tidak ditemukan");
            }

            if (product == null || "INACTIVE".equalsIgnoreCase(product.getStatus())) {
                throw new RuntimeException("Produk dengan ID " + itemReq.getProductId() + " tidak aktif atau tidak ditemukan");
            }
            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Stok tidak mencukupi untuk produk: " + product.getName());
            }

            int newStock = product.getStock() - itemReq.getQuantity();
            String updateStockUrl = productUrl + "/stock";
            restTemplate.patchForObject(updateStockUrl, Map.of("stock", newStock), Object.class);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(itemReq.getQuantity());

            order.addItem(orderItem);
            BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pesanan tidak ditemukan"));
    }

    @Transactional
    public Order payOrder(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Hanya pesanan berstatus PENDING yang dapat dibayar");
        }
        
        order.setStatus(OrderStatus.PAID);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long id) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Hanya pesanan berstatus PENDING yang dapat dibatalkan");
        }

        for (OrderItem item : order.getItems()) {
            String productUrl = CATALOG_URL + "/" + item.getProductId();
            ProductResponse product = restTemplate.getForObject(productUrl, ProductResponse.class);
            
            if (product != null) {
                int restoredStock = product.getStock() + item.getQuantity();
                String updateStockUrl = productUrl + "/stock";
                restTemplate.patchForObject(updateStockUrl, Map.of("stock", restoredStock), Object.class);
            }
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
}