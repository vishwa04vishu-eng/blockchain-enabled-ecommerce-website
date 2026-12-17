package com.vishwa.ecommerce.dto;

import java.time.LocalDateTime;

public class BlockchainVerificationResponse {

    private String orderNumber;
    private VerificationStatus status;
    private boolean verified;
    private String message;
    private String calculatedHash;     // rebuilt from MySQL right now
    private String blockchainHash;     // stored on the blockchain
    private String transactionHash;
    private Long blockNumber;
    private String contractAddress;
    private String network;
    private LocalDateTime recordedOnChainAt;

    public BlockchainVerificationResponse() {
    }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public VerificationStatus getStatus() { return status; }
    public void setStatus(VerificationStatus status) { this.status = status; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCalculatedHash() { return calculatedHash; }
    public void setCalculatedHash(String calculatedHash) { this.calculatedHash = calculatedHash; }

    public String getBlockchainHash() { return blockchainHash; }
    public void setBlockchainHash(String blockchainHash) { this.blockchainHash = blockchainHash; }

    public String getTransactionHash() { return transactionHash; }
    public void setTransactionHash(String transactionHash) { this.transactionHash = transactionHash; }

    public Long getBlockNumber() { return blockNumber; }
    public void setBlockNumber(Long blockNumber) { this.blockNumber = blockNumber; }

    public String getContractAddress() { return contractAddress; }
    public void setContractAddress(String contractAddress) { this.contractAddress = contractAddress; }

    public String getNetwork() { return network; }
    public void setNetwork(String network) { this.network = network; }

    public LocalDateTime getRecordedOnChainAt() { return recordedOnChainAt; }
    public void setRecordedOnChainAt(LocalDateTime recordedOnChainAt) { this.recordedOnChainAt = recordedOnChainAt; }
}