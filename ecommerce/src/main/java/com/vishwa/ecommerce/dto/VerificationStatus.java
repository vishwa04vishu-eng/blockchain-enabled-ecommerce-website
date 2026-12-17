package com.vishwa.ecommerce.dto;

public enum VerificationStatus {
    VERIFIED,             // database data matches the blockchain: authentic
    TAMPERED,             // database data differs from the blockchain: modified after confirmation
    PENDING,              // still being recorded on the blockchain
    FAILED,               // recording on the blockchain failed (admin can retry)
    NOT_RECORDED,         // order has no blockchain record (placed before this feature)
    NOT_FOUND_ON_CHAIN    // we expected a record, but the blockchain has none
}