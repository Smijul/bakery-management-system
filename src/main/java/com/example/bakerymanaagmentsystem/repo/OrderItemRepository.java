package com.example.bakerymanaagmentsystem.repo;

import com.example.bakerymanaagmentsystem.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem,Long> {
}
