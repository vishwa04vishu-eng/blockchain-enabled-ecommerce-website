package com.vishwa.ecommerce.dto;

import java.time.LocalDateTime;

import com.vishwa.ecommerce.entity.BlockchainTransaction;

public class BlockchainTransactionResponse {

    private String orderNumber;
    private String status;
    private String orderHash;
    private String transactionHash;
    private Long blockNumber;
    private String contractAddress;
    private String network;
    private int attempts;
    private String errorMessage;
    private LocalDateTime confirmedAt;

    private BlockchainTransactionResponse() {
    }

    public static BlockchainTransactionResponse from(BlockchainTransaction t) {
        BlockchainTransactionResponse r = new BlockchainTransactionResponse();
        r.orderNumber = t.getOrderNumber();
        r.status = t.getStatus().name();
        r.orderHash = t.getOrderHash();
        r.transactionHash = t.getTxHash();
        r.blockNumber = t.getBlockNumber();
        r.contractAddress = t.getContractAddress();
        r.network = t.getNetworkName();
        r.attempts = t.getAttempts();
        r.errorMessage = t.getErrorMessage();
        r.confirmedAt = t.getConfirmedAt();
        return r;
    }

    public String getOrderNumber() { return orderNumber; }
    public String getStatus() { return status; }
    public String getOrderHash() { return orderHash; }
    public String getTransactionHash() { return transactionHash; }
    public Long getBlockNumber() { return blockNumber; }
    public String getContractAddress() { return contractAddress; }
    public String getNetwork() { return network; }
    public int getAttempts() { return attempts; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
}