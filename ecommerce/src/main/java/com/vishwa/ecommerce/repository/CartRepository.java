package com.vishwa.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vishwa.ecommerce.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // Loads the cart, its items and each item's product in one query (avoids N+1)
    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Cart> findByUserEmail(String email);
}