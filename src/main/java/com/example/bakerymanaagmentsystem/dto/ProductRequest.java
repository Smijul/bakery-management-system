package com.example.bakerymanaagmentsystem.dto;

import java.math.BigDecimal;

public record ProductRequest(
        String name,
        BigDecimal price,
        String description,
        Long categoryId,
        int availableStock,
        int minimumStock
) {}
