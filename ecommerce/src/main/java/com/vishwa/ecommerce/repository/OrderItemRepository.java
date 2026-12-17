package com.vishwa.ecommerce.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vishwa.ecommerce.entity.OrderItem;
import com.vishwa.ecommerce.entity.OrderStatus;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    boolean existsByProductId(Long productId);

        @Query("SELECT COUNT(DISTINCT oi.order.id) FROM OrderItem oi WHERE oi.sellerIdSnapshot = :sellerId")
        long countDistinctOrdersBySellerId(@Param("sellerId") Long sellerId);

        @Query("""
                        SELECT COALESCE(SUM(oi.lineTotal), 0)
                        FROM OrderItem oi
                        WHERE oi.sellerIdSnapshot = :sellerId
                            AND oi.order.status <> :excludedStatus
                        """)
        BigDecimal sumSellerSales(@Param("sellerId") Long sellerId,
                                                            @Param("excludedStatus") OrderStatus excludedStatus);
}