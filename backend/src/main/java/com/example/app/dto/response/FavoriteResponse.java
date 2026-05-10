package com.example.app.dto.response;

import lombok.Data;
import java.util.Date;

@Data
public class FavoriteResponse {
    private Long id;
    private Long productId;
    private String productTitle;
    private String productImage;
    private Double productPrice;
    private Integer productStatus;
    private Date createdAt;
}
