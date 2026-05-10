package com.example.app.service;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.PaymentResponse;
import com.example.app.entity.Order;
import com.example.app.entity.Payment;
import com.example.app.enums.OrderStatus;
import com.example.app.repository.OrderRepository;
import com.example.app.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    private static final String PAY_SECRET = "trading_market_pay_secret";

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public ApiResponse<PaymentResponse> createPayment(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        
        if (!orderOptional.isPresent()) {
            return ApiResponse.error(404, "订单不存在");
        }

        Order order = orderOptional.get();
        
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT.getCode()) {
            return ApiResponse.error(400, "订单状态不允许支付");
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setPayNo("PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(1);
        payment.setPayMethod("MOCK");

        Payment savedPayment = paymentRepository.save(payment);

        PaymentResponse response = new PaymentResponse();
        response.setId(savedPayment.getId());
        response.setOrderId(savedPayment.getOrderId());
        response.setOrderNo(order.getOrderNo());
        response.setPayNo(savedPayment.getPayNo());
        response.setAmount(savedPayment.getAmount());
        response.setStatus(savedPayment.getStatus());
        response.setPayMethod(savedPayment.getPayMethod());
        response.setCreatedAt(savedPayment.getCreatedAt());
        response.setPayUrl("/api/payment/pay?payNo=" + savedPayment.getPayNo());

        return ApiResponse.success("支付订单已创建", response);
    }

    public ApiResponse<PaymentResponse> getPaymentByOrderId(Long orderId) {
        Optional<Payment> paymentOptional = paymentRepository.findByOrderId(orderId);
        
        if (!paymentOptional.isPresent()) {
            return ApiResponse.error(404, "支付记录不存在");
        }

        Payment payment = paymentOptional.get();
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setPayNo(payment.getPayNo());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPayMethod(payment.getPayMethod());
        response.setCreatedAt(payment.getCreatedAt());

        return ApiResponse.success(response);
    }

    public ApiResponse<PaymentResponse> pay(String payNo) {
        Optional<Payment> paymentOptional = paymentRepository.findByPayNo(payNo);
        
        if (!paymentOptional.isPresent()) {
            return ApiResponse.error(404, "支付订单不存在");
        }

        Payment payment = paymentOptional.get();
        
        if (payment.getStatus() != 1) {
            return ApiResponse.error(400, "订单已支付或已取消");
        }

        payment.setStatus(2);
        paymentRepository.save(payment);

        Optional<Order> orderOptional = orderRepository.findById(payment.getOrderId());
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus(OrderStatus.SHIPPING.getCode());
            order.setPayTime(new Date());
            order.setShipTime(new Date());
            orderRepository.save(order);
        }

        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setPayNo(payment.getPayNo());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        response.setPayMethod(payment.getPayMethod());
        response.setCreatedAt(payment.getCreatedAt());

        return ApiResponse.success("支付成功", response);
    }

    public String handleWebhook(Map<String, String> params) {
        String sign = params.get("sign");
        String payNo = params.get("payNo");
        String status = params.get("status");

        if (!verifySign(params)) {
            return "FAIL";
        }

        Optional<Payment> paymentOptional = paymentRepository.findByPayNo(payNo);
        
        if (!paymentOptional.isPresent()) {
            return "FAIL";
        }

        Payment payment = paymentOptional.get();
        
        if ("SUCCESS".equals(status) && payment.getStatus() == 1) {
            payment.setStatus(2);
            paymentRepository.save(payment);

            Optional<Order> orderOptional = orderRepository.findById(payment.getOrderId());
            if (orderOptional.isPresent()) {
                Order order = orderOptional.get();
                order.setStatus(OrderStatus.SHIPPING.getCode());
                order.setPayTime(new Date());
                order.setShipTime(new Date());
                orderRepository.save(order);
            }
        }

        return "SUCCESS";
    }

    private boolean verifySign(Map<String, String> params) {
        String sign = params.get("sign");
        params.remove("sign");
        
        StringBuilder sb = new StringBuilder();
        params.keySet().stream().sorted().forEach(key -> {
            sb.append(key).append("=").append(params.get(key)).append("&");
        });
        sb.append("key=").append(PAY_SECRET);

        String expectedSign = hmacSHA256(sb.toString(), PAY_SECRET);
        return expectedSign.equals(sign);
    }

    private String hmacSHA256(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] digest = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            return "";
        }
    }

    public String generateSign(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        params.keySet().stream().sorted().forEach(key -> {
            sb.append(key).append("=").append(params.get(key)).append("&");
        });
        sb.append("key=").append(PAY_SECRET);
        return hmacSHA256(sb.toString(), PAY_SECRET);
    }
}