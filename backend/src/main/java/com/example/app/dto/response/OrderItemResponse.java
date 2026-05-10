package com.example.app.dto.response;

import lombok.Data;

@Data
public class OrderItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private Double price;
    private Integer quantity;
    private Double totalPrice;
}