package com.example.app.service;

import com.example.app.dto.response.ApiResponse;
import com.example.app.dto.response.ChartDataResponse;
import com.example.app.entity.*;
import com.example.app.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

@Service
public class AdminService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public AdminService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                       ProductRepository productRepository, CategoryRepository categoryRepository,
                       UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public ApiResponse<ChartDataResponse> getChartData() {
        ChartDataResponse response = new ChartDataResponse();
        
        response.setLabels(getLast7DaysLabels());
        response.setOrderCounts(getLast7DaysOrderCounts());
        response.setSalesAmounts(getLast7DaysSalesAmounts());
        response.setCategoryData(getCategorySalesData());
        response.setTopProducts(getTop10Products());
        
        response.setTotalUsers(userRepository.count());
        response.setTodayNewUsers(userRepository.countByCreatedAtAfter(getStartOfDay()));
        response.setTotalSales(getTotalSales());
        response.setTodaySales(getTodaySales());
        response.setTotalOrders(orderRepository.count());
        response.setTodayOrders(orderRepository.countByCreatedAtAfter(getStartOfDay()));
        response.setTotalProducts(productRepository.count());

        return ApiResponse.success(response);
    }
    
    private Date getStartOfDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
    
    private Double getTotalSales() {
        List<Order> orders = orderRepository.findAll();
        double total = 0;
        for (Order order : orders) {
            if (order.getStatus() >= 2 && order.getStatus() <= 4) {
                total += order.getTotalAmount();
            }
        }
        return total;
    }
    
    private Double getTodaySales() {
        Date startOfDay = getStartOfDay();
        List<Order> orders = orderRepository.findOrdersByDateRange(startOfDay, new Date());
        double total = 0;
        for (Order order : orders) {
            if (order.getStatus() >= 2 && order.getStatus() <= 4) {
                total += order.getTotalAmount();
            }
        }
        return total;
    }

    public byte[] exportOrdersToExcel(int month, int year) throws IOException {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, 1, 0, 0, 0);
        Date startDate = calendar.getTime();
        
        calendar.add(Calendar.MONTH, 1);
        Date endDate = calendar.getTime();

        List<Order> orders = orderRepository.findOrdersByDateRange(startDate, endDate);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("订单数据");

        Row headerRow = sheet.createRow(0);
        String[] headers = {"订单号", "用户ID", "订单金额", "状态", "创建时间", "支付时间", "完成时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        int rowNum = 1;
        for (Order order : orders) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(order.getOrderNo());
            row.createCell(1).setCellValue(order.getUserId());
            row.createCell(2).setCellValue(order.getTotalAmount());
            
            String statusDesc = "";
            switch (order.getStatus()) {
                case 1: statusDesc = "待支付"; break;
                case 2: statusDesc = "已支付"; break;
                case 3: statusDesc = "发货中"; break;
                case 4: statusDesc = "已完成"; break;
                case 5: statusDesc = "已取消"; break;
            }
            row.createCell(3).setCellValue(statusDesc);
            row.createCell(4).setCellValue(order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");
            row.createCell(5).setCellValue(order.getPayTime() != null ? order.getPayTime().toString() : "");
            row.createCell(6).setCellValue(order.getCompleteTime() != null ? order.getCompleteTime().toString() : "");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }

    private List<String> getLast7DaysLabels() {
        List<String> labels = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            labels.add(String.format("%d-%02d-%02d", 
                calendar.get(Calendar.YEAR), 
                calendar.get(Calendar.MONTH) + 1, 
                calendar.get(Calendar.DAY_OF_MONTH)));
        }
        
        return labels;
    }

    private List<Integer> getLast7DaysOrderCounts() {
        List<Integer> counts = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            Date startDate = calendar.getTime();
            
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Date endDate = calendar.getTime();
            
            Long count = orderRepository.countOrdersByDateRange(startDate, endDate);
            counts.add(count != null ? count.intValue() : 0);
        }
        
        return counts;
    }
    
    private List<Double> getLast7DaysSalesAmounts() {
        List<Double> amounts = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            Date startDate = calendar.getTime();
            
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            Date endDate = calendar.getTime();
            
            List<Order> orders = orderRepository.findOrdersByDateRange(startDate, endDate);
            double dayAmount = 0;
            for (Order order : orders) {
                if (order.getStatus() >= 2 && order.getStatus() <= 4) {
                    dayAmount += order.getTotalAmount();
                }
            }
            amounts.add(dayAmount);
        }
        
        return amounts;
    }

    private List<Map<String, Object>> getCategorySalesData() {
        List<Map<String, Object>> data = new ArrayList<>();
        List<Category> categories = categoryRepository.findAll();
        
        for (Category category : categories) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", category.getName());
            
            double amount = 0.0;
            List<Product> products = productRepository.findByCategoryId(category.getId());
            for (Product product : products) {
                List<OrderItem> orderItems = orderItemRepository.findByProductId(product.getId());
                for (OrderItem orderItem : orderItems) {
                    amount += orderItem.getPrice() * orderItem.getQuantity();
                }
            }
            item.put("value", amount);
            data.add(item);
        }
        
        return data;
    }

    private List<Map<String, Object>> getTop10Products() {
        List<Map<String, Object>> topProducts = new ArrayList<>();
        List<Object[]> salesStats = orderItemRepository.findProductSalesStats();
        
        int limit = Math.min(10, salesStats.size());
        for (int i = 0; i < limit; i++) {
            Object[] stat = salesStats.get(i);
            Long productId = (Long) stat[0];
            Long totalQuantity = ((Number) stat[1]).longValue();
            Double totalAmount = ((Number) stat[2]).doubleValue();
            
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                Map<String, Object> item = new HashMap<>();
                item.put("id", product.getId());
                item.put("name", product.getTitle());
                item.put("price", product.getPrice());
                item.put("sales", totalQuantity);
                item.put("amount", totalAmount);
                topProducts.add(item);
            }
        }
        
        return topProducts;
    }
}