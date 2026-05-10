package com.example.app.service;

import com.example.app.dto.request.CommentRequest;
import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.CommentResponse;
import com.example.app.entity.Comment;
import com.example.app.entity.Product;
import com.example.app.entity.User;
import com.example.app.repository.CommentRepository;
import com.example.app.repository.ProductRepository;
import com.example.app.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, ProductRepository productRepository,
                         UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public ApiResponse<Page<CommentResponse>> getCommentsByProduct(Long productId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
        Page<CommentResponse> responsePage = comments.map(this::convertToResponse);
        return ApiResponse.success(responsePage);
    }

    @Transactional
    public ApiResponse<CommentResponse> addComment(CommentRequest request, Long userId) {
        Optional<Product> productOptional = productRepository.findById(request.getProductId());
        
        if (!productOptional.isPresent()) {
            return ApiResponse.error(404, "商品不存在");
        }

        Comment comment = new Comment();
        comment.setProductId(request.getProductId());
        comment.setUserId(userId);
        comment.setContent(request.getContent());

        Comment savedComment = commentRepository.save(comment);
        return ApiResponse.success("评论成功", convertToResponse(savedComment));
    }

    private CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setProductId(comment.getProductId());
        response.setUserId(comment.getUserId());
        response.setContent(comment.getContent());
        response.setCreatedAt(comment.getCreatedAt());

        userRepository.findById(comment.getUserId())
            .ifPresent(u -> {
                response.setUserName(u.getNickname() != null ? u.getNickname() : u.getUsername());
                response.setUserAvatar(u.getAvatar());
            });

        return response;
    }
}