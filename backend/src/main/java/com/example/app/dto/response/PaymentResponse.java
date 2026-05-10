package com.example.app.dto.response;

import lombok.Data;

import java.util.Date;

@Data
public class PaymentResponse {

    private Long id;
    private Long orderId;
    private String orderNo;
    private String payNo;
    private Double amount;
    private Integer status;
    private String payMethod;
    private Date createdAt;
    private String payUrl;
}