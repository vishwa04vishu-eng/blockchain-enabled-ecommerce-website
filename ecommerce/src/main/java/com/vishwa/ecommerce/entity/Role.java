package com.vishwa.ecommerce.entity;

/**
 * The roles a user can have. An enum only allows these exact values,
 * so typos are caught at compile time.
 */
public enum Role {
    CUSTOMER,
    SELLER,
    ADMIN
}