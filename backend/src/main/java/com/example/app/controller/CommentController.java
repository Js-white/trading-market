package com.example.app.controller;

import com.example.app.dto.request.CommentRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.CommentResponse;
import com.example.app.entity.User;
import com.example.app.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/comments")
@Tag(name = "评论接口")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "获取商品评论")
    public ResponseEntity<ApiResponse<Page<CommentResponse>>> getComments(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        ApiResponse<Page<CommentResponse>> response = commentService.getCommentsByProduct(productId, pageable);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "添加评论")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal User user) {
        
        ApiResponse<CommentResponse> response = commentService.addComment(request, user.getId());
        return ResponseEntity.status(response.getCode() == 200 ? 201 : 400).body(response);
    }
}