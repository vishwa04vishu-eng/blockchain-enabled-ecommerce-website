package com.vishwa.ecommerce.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.BlockchainVerificationResponse;
import com.vishwa.ecommerce.service.BlockchainService;

@RestController
@RequestMapping("/api/orders")
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    // Verify MY order's authenticity
    @GetMapping("/{orderNumber}/verify")
    public ResponseEntity<BlockchainVerificationResponse> verify(Authentication authentication,
                                                                 @PathVariable String orderNumber) {
        return ResponseEntity.ok(blockchainService.verifyForCustomer(authentication.getName(), orderNumber));
    }
}