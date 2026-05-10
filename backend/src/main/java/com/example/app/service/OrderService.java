package com.example.app.service;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.OrderItemResponse;
import com.example.app.dto.response.OrderResponse;
import com.example.app.entity.*;
import com.example.app.enums.OrderStatus;
import com.example.app.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                       CartItemRepository cartItemRepository, ProductRepository productRepository,
                       PaymentRepository paymentRepository, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ApiResponse<OrderResponse> createOrder(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        if (cartItems.isEmpty()) {
            return ApiResponse.error(400, "购物车为空");
        }

        double totalAmount = 0;
        List<Product> productsToUpdate = new ArrayList<>();

        for (CartItem item : cartItems) {
            Optional<Product> productOptional = productRepository.findByIdForUpdate(item.getProductId());
            
            if (!productOptional.isPresent()) {
                return ApiResponse.error(404, "商品不存在");
            }

            Product product = productOptional.get();
            
            if (product.getStatus() != 1) {
                return ApiResponse.error(400, "商品已下架");
            }

            if (product.getStock() < item.getQuantity()) {
                return ApiResponse.error(400, "商品库存不足");
            }

            product.setStock(product.getStock() - item.getQuantity());
            if (product.getStock() == 0) {
                product.setStatus(2);
            }
            productsToUpdate.add(product);

            totalAmount += product.getPrice() * item.getQuantity();
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PENDING_PAYMENT.getCode());

        Order savedOrder = orderRepository.save(order);

        for (CartItem item : cartItems) {
            Optional<Product> productOptional = productRepository.findById(item.getProductId());
            if (productOptional.isPresent()) {
                Product product = productOptional.get();
                
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(savedOrder.getId());
                orderItem.setProductId(product.getId());
                orderItem.setProductName(product.getTitle());
                
                if (product.getImages() != null) {
                    try {
                        List<String> images = objectMapper.readValue(product.getImages(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                        if (!images.isEmpty()) {
                            orderItem.setProductImage(images.get(0));
                        }
                    } catch (JsonProcessingException e) {
                        orderItem.setProductImage(null);
                    }
                }
                
                orderItem.setPrice(product.getPrice());
                orderItem.setQuantity(item.getQuantity());
                
                orderItemRepository.save(orderItem);
            }
        }

        productRepository.saveAll(productsToUpdate);
        
        cartItemRepository.deleteByUserId(userId);

        return ApiResponse.success("订单创建成功", convertToResponse(savedOrder));
    }

    @Transactional
    public ApiResponse<Void> updateOrderStatus(Long orderId, Integer newStatus) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        
        if (!orderOptional.isPresent()) {
            return ApiResponse.error(404, "订单不存在");
        }

        Order order = orderOptional.get();
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        OrderStatus targetStatus = OrderStatus.fromCode(newStatus);

        if (!canTransition(currentStatus, targetStatus)) {
            return ApiResponse.error(400, "订单状态不允许此操作");
        }

        order.setStatus(newStatus);
        
        if (targetStatus == OrderStatus.PAID) {
            order.setPayTime(new Date());
        } else if (targetStatus == OrderStatus.SHIPPING) {
            order.setShipTime(new Date());
        } else if (targetStatus == OrderStatus.COMPLETED) {
            order.setCompleteTime(new Date());
        } else if (targetStatus == OrderStatus.CANCELLED) {
            order.setCancelTime(new Date());
            restoreStock(orderId);
        }

        orderRepository.save(order);
        return ApiResponse.success("订单状态已更新", null);
    }

    private boolean canTransition(OrderStatus current, OrderStatus target) {
        if (current == null || target == null) {
            return false;
        }

        switch (current) {
            case PENDING_PAYMENT:
                return target == OrderStatus.PAID || target == OrderStatus.CANCELLED;
            case PAID:
                return target == OrderStatus.SHIPPING || target == OrderStatus.CANCELLED;
            case SHIPPING:
                return target == OrderStatus.COMPLETED;
            case COMPLETED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }

    @Transactional
    public void restoreStock(Long orderId) {
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);
        
        for (OrderItem item : orderItems) {
            productRepository.findById(item.getProductId())
                .ifPresent(product -> {
                    product.setStock(product.getStock() + item.getQuantity());
                    product.setStatus(1);
                    productRepository.save(product);
                });
        }
    }

    public ApiResponse<OrderResponse> getOrderById(Long orderId, Long userId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        
        if (!orderOptional.isPresent()) {
            return ApiResponse.error(404, "订单不存在");
        }

        Order order = orderOptional.get();
        
        if (!order.getUserId().equals(userId)) {
            return ApiResponse.error(403, "无权查看此订单");
        }

        return ApiResponse.success(convertToResponse(order));
    }

    public ApiResponse<Page<OrderResponse>> getOrdersByUserId(Long userId, Pageable pageable) {
        Page<Order> orders = orderRepository.findByUserId(userId, pageable);
        Page<OrderResponse> responsePage = orders.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    public ApiResponse<Page<OrderResponse>> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        Page<OrderResponse> responsePage = orders.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    @Transactional
    public void cancelExpiredOrders() {
        Date expireTime = new Date(System.currentTimeMillis() - 15 * 60 * 1000L);
        List<Order> expiredOrders = orderRepository.findOrdersToCancel(
            OrderStatus.PENDING_PAYMENT.getCode(), expireTime);

        for (Order order : expiredOrders) {
            order.setStatus(OrderStatus.CANCELLED.getCode());
            order.setCancelTime(new Date());
            orderRepository.save(order);
            restoreStock(order.getId());
        }
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private OrderResponse convertToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setStatusDesc(OrderStatus.fromCode(order.getStatus()) != null 
            ? OrderStatus.fromCode(order.getStatus()).getDescription() : "未知");
        response.setPayTime(order.getPayTime());
        response.setShipTime(order.getShipTime());
        response.setCompleteTime(order.getCompleteTime());
        response.setCancelTime(order.getCancelTime());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        
        for (OrderItem item : orderItems) {
            OrderItemResponse itemResponse = new OrderItemResponse();
            itemResponse.setId(item.getId());
            itemResponse.setProductId(item.getProductId());
            itemResponse.setProductName(item.getProductName());
            itemResponse.setProductImage(item.getProductImage());
            itemResponse.setPrice(item.getPrice());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setTotalPrice(item.getPrice() * item.getQuantity());
            itemResponses.add(itemResponse);
        }
        
        response.setItems(itemResponses);
        
        return response;
    }
}