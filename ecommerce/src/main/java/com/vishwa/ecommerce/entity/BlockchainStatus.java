package com.vishwa.ecommerce.entity;

public enum BlockchainStatus {
    PENDING,    // hash saved in MySQL, not yet on the blockchain
    CONFIRMED,  // hash is on the blockchain
    FAILED      // sending failed (chain down, etc.); can be retried
}