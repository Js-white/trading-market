package com.example.app.service;

import com.example.app.dto.request.CartItemRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.CartItemResponse;
import com.example.app.entity.CartItem;
import com.example.app.entity.Product;
import com.example.app.repository.CartItemRepository;
import com.example.app.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository,
                      ObjectMapper objectMapper) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    public ApiResponse<List<CartItemResponse>> getCartItems(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        List<CartItemResponse> responses = new ArrayList<>();
        
        for (CartItem item : cartItems) {
            responses.add(convertToResponse(item));
        }
        
        return ApiResponse.success(responses);
    }

    @Transactional
    public ApiResponse<CartItemResponse> addToCart(CartItemRequest request, Long userId) {
        Optional<Product> productOptional = productRepository.findById(request.getProductId());
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Product product = productOptional.get();
        
        if (product.getStatus() != 1 || product.getStock() <= 0) {
            return ApiResponse.error(400, "商品已售罄");
        }

        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        
        CartItem cartItem;
        if (existingItem.isPresent()) {
            cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + (request.getQuantity() != null ? request.getQuantity() : 1);
            
            if (newQuantity > product.getStock()) {
                return ApiResponse.error(400, "库存不足");
            }
            
            cartItem.setQuantity(newQuantity);
        } else {
            cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
        }

        CartItem savedItem = cartItemRepository.save(cartItem);
        return ApiResponse.success("已添加到购物车", convertToResponse(savedItem));
    }

    @Transactional
    public ApiResponse<Void> updateCartItem(Long itemId, Integer quantity, Long userId) {
        Optional<CartItem> cartItemOptional = cartItemRepository.findById(itemId);
        
        if (!cartItemOptional.isPresent()) {
            return ApiResponse.error(404, "购物车项不存在");
        }

        CartItem cartItem = cartItemOptional.get();
        
        if (!cartItem.getUserId().equals(userId)) {
            return ApiResponse.error(403, "无权修改此购物车项");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return ApiResponse.success("已移除商品", null);
        }

        Optional<Product> productOptional = productRepository.findById(cartItem.getProductId());
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        if (quantity > productOptional.get().getStock()) {
            return ApiResponse.error(400, "库存不足");
        }

        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);

        return ApiResponse.success("数量已更新", null);
    }

    @Transactional
    public ApiResponse<Void> removeFromCart(Long productId, Long userId) {
        cartItemRepository.deleteByUserIdAndProductId(userId, productId);
        return ApiResponse.success("已从购物车移除", null);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartItemResponse convertToResponse(CartItem cartItem) {
        CartItemResponse response = new CartItemResponse();
        response.setId(cartItem.getId());
        response.setProductId(cartItem.getProductId());
        response.setQuantity(cartItem.getQuantity());

        productRepository.findById(cartItem.getProductId())
            .ifPresent(product -> {
                response.setProductName(product.getTitle());
                response.setProductPrice(product.getPrice());
                
                if (product.getImages() != null) {
                    try {
                        List<String> images = objectMapper.readValue(product.getImages(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
                        if (!images.isEmpty()) {
                            response.setProductImage(images.get(0));
                        }
                    } catch (JsonProcessingException e) {
                        response.setProductImage(null);
                    }
                }
            });

        response.setTotalPrice(response.getProductPrice() * response.getQuantity());
        return response;
    }
}