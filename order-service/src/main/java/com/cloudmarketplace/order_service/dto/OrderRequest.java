package com.cloudmarketplace.order_service.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private String customerEmail;
    private List<OrderItemRequest> items;

}
