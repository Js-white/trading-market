package com.example.app.controller;

import com.example.app.dto.request.CartItemRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.CartItemResponse;
import com.example.app.entity.User;
import com.example.app.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "购物车接口")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "获取购物车列表")
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getCart(@AuthenticationPrincipal User user) {
        ApiResponse<List<CartItemResponse>> response = cartService.getCartItems(user.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "添加商品到购物车")
    public ResponseEntity<ApiResponse<CartItemResponse>> addToCart(
            @Valid @RequestBody CartItemRequest request,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<CartItemResponse> response = cartService.addToCart(request, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : 400).body(response);
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "更新购物车数量")
    public ResponseEntity<ApiResponse<Void>> updateCartItem(
            @PathVariable Long itemId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = cartService.updateCartItem(itemId, quantity, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "移除购物车商品")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = cartService.removeFromCart(productId, user.getId());
        return ResponseEntity.ok(response);
    }
}