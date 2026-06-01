package com.example.bakerymanaagmentsystem.dto;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        String description,
        boolean isAvailable,
        String categoryName,
        int availableStock,
        int minimumStock
) {}