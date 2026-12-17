package com.vishwa.ecommerce.dto;

import java.util.List;

public record DashboardResponse(
        DashboardStats stats,
        List<OrderSummaryResponse> recentOrders,
        List<ProductResponse> lowStockProducts) {
}