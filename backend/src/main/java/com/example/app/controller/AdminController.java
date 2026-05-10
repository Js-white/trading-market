package com.example.app.controller;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ChartDataResponse;
import com.example.app.dto.response.OrderResponse;
import com.example.app.service.AdminService;
import com.example.app.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "管理后台接口")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, OrderService orderService) {
        this.adminService = adminService;
        this.orderService = orderService;
    }

    @GetMapping("/chart-data")
    @Operation(summary = "获取图表数据")
    public ResponseEntity<ApiResponse<ChartDataResponse>> getChartData() {
        ApiResponse<ChartDataResponse> response = adminService.getChartData();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders")
    @Operation(summary = "获取所有订单")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        ApiResponse<Page<OrderResponse>> response = orderService.getAllOrders(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export/orders")
    @Operation(summary = "导出订单数据")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year) throws IOException {
        
        if (month == 0 || year == 0) {
            LocalDate now = LocalDate.now();
            month = now.getMonthValue();
            year = now.getYear();
        }

        byte[] excelData = adminService.exportOrdersToExcel(month, year);
        
        String filename = String.format("orders_%d_%02d.xlsx", year, month);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", filename);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
    
    @PutMapping("/orders/{id}/status")
    @Operation(summary = "更新订单状态")
    public ResponseEntity<ApiResponse<Void>> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        
        ApiResponse<Void> response = orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok(response);
    }
}