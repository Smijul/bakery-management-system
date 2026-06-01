package com.example.bakerymanaagmentsystem.dto;

public record InventoryResponse(
        Long id,
        Long productId,
        int availableStock,
        int minimumStock
) {

}
