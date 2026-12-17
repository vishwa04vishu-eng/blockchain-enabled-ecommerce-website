package com.vishwa.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.DashboardResponse;
import com.vishwa.ecommerce.dto.OrderSummaryResponse;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.service.DashboardService;

// Admin only: SecurityConfig protects everything under /api/admin/**
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    public AdminDashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @GetMapping("/recent-orders")
    public ResponseEntity<List<OrderSummaryResponse>> recentOrders(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(dashboardService.getRecentOrders(limit));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> lowStock(
            @RequestParam(required = false) Integer threshold,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(dashboardService.getLowStockProducts(threshold, limit));
    }
}