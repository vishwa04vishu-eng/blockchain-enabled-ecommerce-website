package com.vishwa.ecommerce.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vishwa.ecommerce.blockchain.BlockchainProperties;
import com.vishwa.ecommerce.dto.BlockchainStats;
import com.vishwa.ecommerce.dto.DashboardResponse;
import com.vishwa.ecommerce.dto.DashboardStats;
import com.vishwa.ecommerce.dto.OrderSummaryResponse;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.entity.BlockchainStatus;
import com.vishwa.ecommerce.entity.OrderStatus;
import com.vishwa.ecommerce.entity.Role;
import com.vishwa.ecommerce.repository.BlockchainTransactionRepository;
import com.vishwa.ecommerce.repository.OrderRepository;
import com.vishwa.ecommerce.repository.ProductRepository;
import com.vishwa.ecommerce.repository.UserRepository;

@Service
public class DashboardService {

    private static final int DEFAULT_RECENT_ORDERS = 5;
    private static final int DEFAULT_LOW_STOCK_ROWS = 10;
    private static final int MAX_LIMIT = 50;

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final BlockchainTransactionRepository blockchainRepository;
    private final BlockchainProperties blockchainProperties;
    private final int defaultLowStockThreshold;

    public DashboardService(UserRepository userRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository,
                            BlockchainTransactionRepository blockchainRepository,
                            BlockchainProperties blockchainProperties,
                            @Value("${dashboard.low-stock-threshold:5}") int defaultLowStockThreshold) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.blockchainRepository = blockchainRepository;
        this.blockchainProperties = blockchainProperties;
        this.defaultLowStockThreshold = defaultLowStockThreshold;
    }

    // Everything for the dashboard page, read in ONE read-only transaction
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        return new DashboardResponse(
                buildStats(),
                getRecentOrders(DEFAULT_RECENT_ORDERS),
                getLowStockProducts(null, DEFAULT_LOW_STOCK_ROWS));
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getRecentOrders(int limit) {
        // Newest first; the page request limits how many rows MySQL returns
        PageRequest page = PageRequest.of(0, clampLimit(limit),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return orderRepository.findAll(page).getContent().stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(Integer threshold, int limit) {
        int effectiveThreshold = (threshold == null) ? defaultLowStockThreshold : Math.max(threshold, 0);
        return productRepository.findLowStock(effectiveThreshold, PageRequest.of(0, clampLimit(limit))).stream()
                .map(ProductResponse::from)
                .toList();
    }

    // ----- helpers -----

    private DashboardStats buildStats() {
        BigDecimal revenue = orderRepository.sumTotalAmountExcludingStatus(OrderStatus.CANCELLED);
        if (revenue == null) { // no orders yet
            revenue = BigDecimal.ZERO;
        }
        revenue = revenue.setScale(2, RoundingMode.HALF_UP);

        // One entry per status, always present (even with 0), in a fixed order
        Map<String, Long> ordersByStatus = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(status.name(), orderRepository.countByStatus(status));
        }

        BlockchainStats blockchain = new BlockchainStats(
                blockchainProperties.enabled(),
                blockchainRepository.countByStatus(BlockchainStatus.CONFIRMED),
                blockchainRepository.countByStatus(BlockchainStatus.PENDING),
                blockchainRepository.countByStatus(BlockchainStatus.FAILED));

        return new DashboardStats(
                userRepository.count(),
                userRepository.countByRole(Role.CUSTOMER),
                productRepository.count(),
                orderRepository.count(),
                revenue,
                ordersByStatus,
                defaultLowStockThreshold,
                productRepository.countByStockQuantityLessThanEqual(defaultLowStockThreshold),
                productRepository.countByStockQuantity(0),
                blockchain);
    }

    // Keeps the limit between 1 and 50, so nobody can request a million rows
    private int clampLimit(int limit) {
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }
}