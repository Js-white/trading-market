package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.FavoriteResponse;
import com.example.app.entity.User;
import com.example.app.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorites")
@Tag(name = "收藏接口")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    @Operation(summary = "获取收藏列表")
    public ResponseEntity<ApiResponse<Page<FavoriteResponse>>> getFavorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        ApiResponse<Page<FavoriteResponse>> response = favoriteService.getFavorites(user.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/{productId}")
    @Operation(summary = "检查是否已收藏")
    public ResponseEntity<ApiResponse<Boolean>> checkFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Boolean> response = favoriteService.checkFavorite(user.getId(), productId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{productId}")
    @Operation(summary = "添加收藏")
    public ResponseEntity<ApiResponse<FavoriteResponse>> addFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<FavoriteResponse> response = favoriteService.addFavorite(productId, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : 400).body(response);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "取消收藏")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = favoriteService.removeFavorite(productId, user.getId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    @Operation(summary = "清空收藏")
    public ResponseEntity<ApiResponse<Void>> clearFavorites(@AuthenticationPrincipal User user) {
        ApiResponse<Void> response = favoriteService.clearFavorites(user.getId());
        return ResponseEntity.ok(response);
    }
}
