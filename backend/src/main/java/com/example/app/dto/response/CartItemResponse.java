package com.example.app.dto.response;

import lombok.Data;

@Data
public class CartItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private Double productPrice;
    private Integer quantity;
    private Double totalPrice;
}