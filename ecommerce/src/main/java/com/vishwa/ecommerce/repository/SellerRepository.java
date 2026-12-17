package com.vishwa.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.vishwa.ecommerce.entity.Seller;

public interface SellerRepository extends JpaRepository<Seller, Long> {

    @EntityGraph(attributePaths = {"user", "allowedCategory"})
    Optional<Seller> findByUserEmail(String email);

    @EntityGraph(attributePaths = {"user", "allowedCategory"})
    Optional<Seller> findByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = {"user", "allowedCategory"})
    List<Seller> findByActiveTrueOrderByStoreNameAsc();

    boolean existsByStoreNameIgnoreCase(String storeName);

    boolean existsByAllowedCategory_Id(Long categoryId);
}