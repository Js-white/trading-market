package com.example.app.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CartItemRequest {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    private Integer quantity = 1;
}