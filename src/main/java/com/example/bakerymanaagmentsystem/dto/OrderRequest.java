package com.example.bakerymanaagmentsystem.dto;

import java.util.List;

public record OrderRequest(
        Long customerId,
        String orderType,   // TAKEAWAY / DELIVERY
        String address,
        List<OrderItemRequest> items
) {
}
