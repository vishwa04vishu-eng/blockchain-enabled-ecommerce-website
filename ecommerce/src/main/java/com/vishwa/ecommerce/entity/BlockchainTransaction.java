package com.vishwa.ecommerce.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "blockchain_transactions", indexes = {
        @Index(name = "idx_bc_status", columnList = "status"),
        @Index(name = "idx_bc_tx_hash", columnList = "tx_hash")
})
public class BlockchainTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One order has at most one blockchain record (unique = true)
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    // Copied from the order for fast lookups
    @Column(name = "order_number", nullable = false, unique = true, length = 30)
    private String orderNumber;

    // SHA-256 as 64 hex characters, calculated at checkout time
    @Column(name = "order_hash", nullable = false, length = 64)
    private String orderHash;

    @Column(name = "contract_address", nullable = false, length = 42)
    private String contractAddress;

    @Column(name = "network_name", nullable = false, length = 50)
    private String networkName;

    // The blockchain transaction id (0x + 64 hex characters)
    @Column(name = "tx_hash", length = 66)
    private String txHash;

    @Column(name = "block_number")
    private Long blockNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BlockchainStatus status = BlockchainStatus.PENDING;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    public BlockchainTransaction() {
    }

    public BlockchainTransaction(Order order, String orderHash, String contractAddress, String networkName) {
        this.order = order;
        this.orderNumber = order.getOrderNumber();
        this.orderHash = orderHash;
        this.contractAddress = contractAddress;
        this.networkName = networkName;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void markConfirmed(String txHash, Long blockNumber) {
        this.status = BlockchainStatus.CONFIRMED;
        this.txHash = txHash;
        this.blockNumber = blockNumber;
        this.errorMessage = null;
        this.confirmedAt = LocalDateTime.now();
        this.attempts++;
    }

    public void markFailed(String message) {
        this.status = BlockchainStatus.FAILED;
        this.errorMessage = message;
        this.attempts++;
    }

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public String getOrderNumber() { return orderNumber; }
    public String getOrderHash() { return orderHash; }
    public String getContractAddress() { return contractAddress; }
    public String getNetworkName() { return networkName; }
    public String getTxHash() { return txHash; }
    public Long getBlockNumber() { return blockNumber; }
    public BlockchainStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
}