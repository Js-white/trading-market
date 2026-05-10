package com.example.app.controller;

import com.example.app.dto.request.ProductCreateRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ProductResponse;
import com.example.app.entity.User;
import com.example.app.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@Tag(name = "商品接口")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "获取商品列表")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        ApiResponse<Page<ProductResponse>> response;
        if (keyword != null && !keyword.isEmpty()) {
            response = productService.searchProducts(keyword, pageable);
        } else if (categoryId != null) {
            response = productService.getProductsByCategory(categoryId, pageable);
        } else {
            response = productService.getAllProducts(pageable);
        }
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ApiResponse<ProductResponse> response = productService.getProductById(id);
        return ResponseEntity.status(response.getCode() == 200 ? 200 : 404).body(response);
    }

    @PostMapping
    @Operation(summary = "发布商品")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestPart("request") ProductCreateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal User user) {
        
        log.info("=== 商品发布请求 ===");
        log.info("用户ID: {}", user != null ? user.getId() : "null");
        log.info("商品标题: {}", request.getTitle());
        log.info("图片数量: {}", images != null ? images.size() : 0);
        if (images != null && !images.isEmpty()) {
            for (int i = 0; i < images.size(); i++) {
                MultipartFile img = images.get(i);
                log.info("图片[{}]: 文件名={}, 大小={} bytes, 类型={}", 
                    i, img.getOriginalFilename(), img.getSize(), img.getContentType());
            }
        }
        log.info("==================");
        
        ApiResponse<ProductResponse> response = productService.createProduct(request, user.getId(), images);
        return ResponseEntity.status(response.getCode() == 200 ? 201 : 400).body(response);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新商品状态")
    public ResponseEntity<ApiResponse<Void>> updateProductStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = productService.updateProductStatus(id, status, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的发布商品")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getMyProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        ApiResponse<Page<ProductResponse>> response = productService.getMyProducts(user.getId(), pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新商品")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestPart(value = "request", required = false) ProductCreateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<ProductResponse> response = productService.updateProduct(id, request, user.getId(), images);
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<Void> response = productService.deleteProduct(id, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 200 : response.getCode()).body(response);
    }
}