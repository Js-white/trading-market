package com.example.app.dto.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ProductResponse {

    private Long id;
    private String title;
    private Double price;
    private Double originalPrice;
    private String description;
    private List<String> images;
    private Long categoryId;
    private String categoryName;
    private Integer status;
    private String statusDesc;
    private Integer stock;
    private Long userId;
    private String userName;
    private String userAvatar;
    private String contactInfo;
    private Integer views;
    private Date createdAt;
}