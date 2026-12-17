package com.vishwa.ecommerce.dto;

import java.math.BigDecimal;

public class SellerDashboardResponse {

    private long totalProducts;
    private long lowStockProducts;
    private long totalOrders;
    private BigDecimal totalSales;

    public SellerDashboardResponse(long totalProducts, long lowStockProducts,
                                   long totalOrders, BigDecimal totalSales) {
        this.totalProducts = totalProducts;
        this.lowStockProducts = lowStockProducts;
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
    }

    public long getTotalProducts() { return totalProducts; }
    public long getLowStockProducts() { return lowStockProducts; }
    public long getTotalOrders() { return totalOrders; }
    public BigDecimal getTotalSales() { return totalSales; }
}