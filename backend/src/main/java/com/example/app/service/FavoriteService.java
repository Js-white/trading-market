package com.example.app.service;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.FavoriteResponse;
import com.example.app.entity.Favorite;
import com.example.app.entity.Product;
import com.example.app.repository.FavoriteRepository;
import com.example.app.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public FavoriteService(FavoriteRepository favoriteRepository, ProductRepository productRepository,
                          ObjectMapper objectMapper) {
        this.favoriteRepository = favoriteRepository;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    public ApiResponse<Page<FavoriteResponse>> getFavorites(Long userId, Pageable pageable) {
        Page<Favorite> favorites = favoriteRepository.findByUserId(userId, pageable);
        Page<FavoriteResponse> responses = favorites.map(this::convertToResponse);
        return ApiResponse.success(responses);
    }

    public ApiResponse<Boolean> checkFavorite(Long userId, Long productId) {
        boolean exists = favoriteRepository.existsByUserIdAndProductId(userId, productId);
        return ApiResponse.success(exists);
    }

    @Transactional
    public ApiResponse<FavoriteResponse> addFavorite(Long productId, Long userId) {
        Optional<Product> productOptional = productRepository.findById(productId);
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Optional<Favorite> existingFavorite = favoriteRepository.findByUserIdAndProductId(userId, productId);
        if (existingFavorite.isPresent()) {
            return ApiResponse.success("已收藏", convertToResponse(existingFavorite.get()));
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        
        Favorite savedFavorite = favoriteRepository.save(favorite);
        return ApiResponse.success("收藏成功", convertToResponse(savedFavorite));
    }

    @Transactional
    public ApiResponse<Void> removeFavorite(Long productId, Long userId) {
        favoriteRepository.deleteByUserIdAndProductId(userId, productId);
        return ApiResponse.success("已取消收藏", null);
    }

    @Transactional
    public ApiResponse<Void> clearFavorites(Long userId) {
        favoriteRepository.deleteByUserId(userId);
        return ApiResponse.success("已清空收藏", null);
    }

    private FavoriteResponse convertToResponse(Favorite favorite) {
        FavoriteResponse response = new FavoriteResponse();
        response.setId(favorite.getId());
        response.setProductId(favorite.getProductId());
        response.setCreatedAt(favorite.getCreatedAt());

        productRepository.findById(favorite.getProductId())
            .ifPresent(product -> {
                response.setProductTitle(product.getTitle());
                response.setProductPrice(product.getPrice());
                response.setProductStatus(product.getStatus());
                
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

        return response;
    }
}
