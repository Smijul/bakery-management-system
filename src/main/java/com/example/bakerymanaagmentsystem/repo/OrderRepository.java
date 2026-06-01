package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.enums.OrderStatus;
import com.example.bakerymanaagmentsystem.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface OrderRepository extends JpaRepository<Order,Long> {

    long countByStatus(OrderStatus status);

    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.createdAt >= :startOfDay AND o.status = 'COMPLETED'")
    BigDecimal calculateRevenueForPeriod(@Param("startOfDay") LocalDateTime startOfDay);


    @Query("SELECT SUM(o.totalAmount) FROM  Order o where o.status='COMPLETED'")
    BigDecimal calculateTotalRevenue();
}
