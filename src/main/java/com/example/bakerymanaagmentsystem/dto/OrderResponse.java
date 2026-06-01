package com.example.bakerymanaagmentsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderId,
        String email,
        String orderType,
        String address,
        String status,
        LocalDateTime orderDate,
        BigDecimal totalAmount,
        CustomerResponse customer,
        List<OrderItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
