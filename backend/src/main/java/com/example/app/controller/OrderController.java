package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.OrderResponse;
import com.example.app.entity.User;
import com.example.app.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "订单接口")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "创建订单")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@AuthenticationPrincipal User user) {
        ApiResponse<OrderResponse> response = orderService.createOrder(user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 201 : 400).body(response);
    }

    @GetMapping
    @Operation(summary = "获取用户订单列表")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        ApiResponse<Page<OrderResponse>> response = orderService.getOrdersByUserId(user.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "获取订单详情")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<OrderResponse> response = orderService.getOrderById(orderId, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "更新订单状态")
    public ResponseEntity<ApiResponse<Void>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }
}