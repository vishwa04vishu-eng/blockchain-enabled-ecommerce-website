package com.vishwa.ecommerce.blockchain;

// What the contract returns for an order
public record RegistryRecord(byte[] hash, long timestamp, boolean exists) {
}