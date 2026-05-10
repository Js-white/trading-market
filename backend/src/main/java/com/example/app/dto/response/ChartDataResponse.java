package com.example.app.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ChartDataResponse {

    private List<String> labels;
    private List<Integer> orderCounts;
    private List<Double> salesAmounts;
    private List<Map<String, Object>> categoryData;
    private List<Map<String, Object>> topProducts;
    
    private Long totalUsers;
    private Long todayNewUsers;
    private Double totalSales;
    private Double todaySales;
    private Long totalOrders;
    private Long todayOrders;
    private Long totalProducts;
}