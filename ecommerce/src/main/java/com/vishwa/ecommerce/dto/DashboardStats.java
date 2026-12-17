package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;
import java.util.Map;

public record DashboardStats(
        long totalUsers,
        long totalCustomers,
        long totalProducts,
        long totalOrders,
        BigDecimal totalRevenue,
        Map<String, Long> ordersByStatus,
        int lowStockThreshold,
        long lowStockCount,
        long outOfStockCount,
        BlockchainStats blockchain) {
}