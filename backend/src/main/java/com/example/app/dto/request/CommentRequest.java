package com.example.app.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CommentRequest {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotBlank(message = "评论内容不能为空")
    private String content;
}