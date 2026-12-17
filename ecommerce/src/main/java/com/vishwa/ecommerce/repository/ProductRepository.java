package com.vishwa.ecommerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vishwa.ecommerce.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

        @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
            SELECT p FROM Product p
            WHERE (:categoryId IS NULL OR p.category.id = :categoryId)
              AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Product> search(@Param("keyword") String keyword,
                         @Param("categoryId") Long categoryId,
                         Pageable pageable);

                @EntityGraph(attributePaths = {"category", "seller"})
                @Query("""
                                                SELECT p FROM Product p
                                                WHERE p.seller.id = :sellerId
                                                        AND LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                                """)
                Page<Product> searchBySeller(@Param("sellerId") Long sellerId,
                                                                                                                                 @Param("keyword") String keyword,
                                                                                                                                 Pageable pageable);

                @EntityGraph(attributePaths = {"category", "seller"})
                @Query("SELECT p FROM Product p WHERE p.seller.id = :sellerId")
                Page<Product> findSellerProducts(@Param("sellerId") Long sellerId, Pageable pageable);

                @EntityGraph(attributePaths = {"category", "seller"})
                Optional<Product> findByIdAndSeller_Id(Long id, Long sellerId);

                long countBySeller_Id(Long sellerId);

                long countBySeller_IdAndStockQuantityLessThanEqual(Long sellerId, int threshold);

    boolean existsByCategoryId(Long categoryId);

    // ----- dashboard -----

    // Products at or below the threshold. This includes products with 0 stock.
    long countByStockQuantityLessThanEqual(int threshold);

    // Products that are completely out of stock
    long countByStockQuantity(int stockQuantity);

    // Lowest stock first. The Pageable is only used to limit the number of rows.
        @EntityGraph(attributePaths = {"category", "seller"})
    @Query("""
            SELECT p FROM Product p
            WHERE p.stockQuantity <= :threshold
            ORDER BY p.stockQuantity ASC, p.name ASC
            """)
    List<Product> findLowStock(@Param("threshold") int threshold, Pageable pageable);
}