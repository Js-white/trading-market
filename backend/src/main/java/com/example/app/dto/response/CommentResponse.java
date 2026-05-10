package com.example.app.dto.response;

import lombok.Data;

import java.util.Date;

@Data
public class CommentResponse {

    private Long id;
    private Long productId;
    private Long userId;
    private String userName;
    private String userAvatar;
    private String content;
    private Date createdAt;
}