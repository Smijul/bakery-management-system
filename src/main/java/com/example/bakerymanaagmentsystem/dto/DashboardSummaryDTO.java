package com.example.bakerymanaagmentsystem.dto;

import java.math.BigDecimal;

public record DashboardSummaryDTO(
         long totalOrders,
         long pendingOrders,
         long completedOrders,
         BigDecimal todaysRevenue,
         BigDecimal totalRevenuem,

        // Customers
         long totalCustomersm,
         long newCustomersToday,

        // Products & Inventory
         long totalProducts,
         long lowStockCount,      // items below minimumStock

        // Payments
         long pendingPayments,
         long failedPayments
) {
}
