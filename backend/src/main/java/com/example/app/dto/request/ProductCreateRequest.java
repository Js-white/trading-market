package com.example.app.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ProductCreateRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotNull(message = "价格不能为空")
    private Double price;

    private Double originalPrice;

    private String description;

    private Long categoryId;

    private Integer stock;

    private String contactInfo;
}