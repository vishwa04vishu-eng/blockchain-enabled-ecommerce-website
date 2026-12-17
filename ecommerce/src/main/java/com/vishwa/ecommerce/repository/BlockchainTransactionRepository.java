package com.vishwa.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vishwa.ecommerce.entity.BlockchainStatus;
import com.vishwa.ecommerce.entity.BlockchainTransaction;

public interface BlockchainTransactionRepository extends JpaRepository<BlockchainTransaction, Long> {

    Optional<BlockchainTransaction> findByOrderNumber(String orderNumber);

    long countByStatus(BlockchainStatus status);
}