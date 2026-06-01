package com.example.bakerymanaagmentsystem.dto;

public record OrderItemRequest(
        Long productId,
        int quantity
) {
}
