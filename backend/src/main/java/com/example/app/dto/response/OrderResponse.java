package com.example.app.dto.response;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderResponse {

    private Long id;
    private String orderNo;
    private Double totalAmount;
    private Integer status;
    private String statusDesc;
    private Date payTime;
    private Date shipTime;
    private Date completeTime;
    private Date cancelTime;
    private Date createdAt;
    private List<OrderItemResponse> items;
}