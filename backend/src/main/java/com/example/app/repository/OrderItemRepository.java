package com.example.app.repository;

import com.example.app.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    void deleteByOrderId(Long orderId);
    
    List<OrderItem> findByProductId(Long productId);
    
    @Query("SELECT oi.productId, SUM(oi.quantity) as totalQuantity, SUM(oi.price * oi.quantity) as totalAmount " +
           "FROM OrderItem oi GROUP BY oi.productId ORDER BY totalQuantity DESC")
    List<Object[]> findProductSalesStats();
}