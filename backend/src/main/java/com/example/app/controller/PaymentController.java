package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.PaymentResponse;
import com.example.app.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@Tag(name = "支付接口")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create/{orderId}")
    @Operation(summary = "创建支付订单")
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(@PathVariable Long orderId) {
        ApiResponse<PaymentResponse> response = paymentService.createPayment(orderId);
        return ResponseEntity.status(response.getCode() == 200 ? 201 : 400).body(response);
    }

    @PostMapping("/pay")
    @Operation(summary = "模拟支付")
    public ResponseEntity<ApiResponse<PaymentResponse>> pay(@RequestParam String payNo) {
        ApiResponse<PaymentResponse> response = paymentService.pay(payNo);
        return ResponseEntity.status(response.getCode() == 200 ? 200 : 400).body(response);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "获取支付信息")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByOrderId(@PathVariable Long orderId) {
        ApiResponse<PaymentResponse> response = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.status(response.getCode() == 200 ? 200 : 404).body(response);
    }

    @PostMapping("/webhook")
    @Operation(summary = "支付回调")
    public ResponseEntity<String> handleWebhook(@RequestBody Map<String, String> params) {
        String result = paymentService.handleWebhook(params);
        return ResponseEntity.ok(result);
    }
}
