package com.vishwa.ecommerce.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vishwa.ecommerce.entity.Order;
import com.vishwa.ecommerce.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    boolean existsByOrderNumber(String orderNumber);

    // Customer: my orders
    @EntityGraph(attributePaths = "user")
    Page<Order> findByUserEmail(String email, Pageable pageable);

    // Customer: one of MY orders (the email filter blocks access to other people's orders)
    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findByOrderNumberAndUserEmail(String orderNumber, String email);

    // Admin
    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findByOrderNumber(String orderNumber);

    @Override
    @EntityGraph(attributePaths = "user")
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

        @Query(value = """
            SELECT DISTINCT o FROM CustomerOrder o JOIN o.items i
            WHERE i.sellerIdSnapshot = :sellerId
            """,
            countQuery = """
            SELECT COUNT(DISTINCT o.id) FROM CustomerOrder o JOIN o.items i
            WHERE i.sellerIdSnapshot = :sellerId
            """)
        Page<Order> findSellerOrders(@Param("sellerId") Long sellerId, Pageable pageable);

    // ----- dashboard -----

    long countByStatus(OrderStatus status);

    // JPQL uses the ENTITY name we set in Order.java: CustomerOrder (not "Order", which is a reserved word).
    // SUM() returns null when there are no rows, so the service converts null to zero.
    @Query("SELECT SUM(o.totalAmount) FROM CustomerOrder o WHERE o.status <> :excluded")
    BigDecimal sumTotalAmountExcludingStatus(@Param("excluded") OrderStatus excluded);
}