package com.example.app.repository;

import com.example.app.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByUserId(Long userId, Pageable pageable);

    Page<Order> findByStatus(Integer status, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt < :time")
    List<Order> findOrdersToCancel(@Param("status") Integer status, @Param("time") Date time);

    @Modifying
    @Query("UPDATE Order o SET o.status = :newStatus, o.cancelTime = :cancelTime WHERE o.id = :id AND o.status = :oldStatus")
    int updateStatusToCancelled(@Param("id") Long id, @Param("oldStatus") Integer oldStatus, 
                                @Param("newStatus") Integer newStatus, @Param("cancelTime") Date cancelTime);

    @Query("SELECT o FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt < :endDate")
    List<Order> findOrdersByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :startDate AND o.createdAt < :endDate")
    Long countOrdersByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status AND o.createdAt >= :startDate AND o.createdAt < :endDate")
    Double sumOrderAmountByStatusAndDateRange(@Param("status") Integer status, 
                                              @Param("startDate") Date startDate, 
                                              @Param("endDate") Date endDate);

    long countByCreatedAtAfter(Date date);
}