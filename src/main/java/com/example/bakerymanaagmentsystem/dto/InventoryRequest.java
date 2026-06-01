package com.example.bakerymanaagmentsystem.dto;

public record InventoryRequest(
        Long productId,
        int availableStock,
        int minimumStock
) {
}
