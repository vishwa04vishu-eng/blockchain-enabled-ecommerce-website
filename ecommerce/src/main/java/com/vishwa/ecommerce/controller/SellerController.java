package com.vishwa.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.dto.SellerDashboardResponse;
import com.vishwa.ecommerce.dto.SellerOrderResponse;
import com.vishwa.ecommerce.dto.SellerProductRequest;
import com.vishwa.ecommerce.dto.SellerResponse;
import com.vishwa.ecommerce.dto.StockUpdateRequest;
import com.vishwa.ecommerce.service.SellerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @GetMapping("/profile")
    public ResponseEntity<SellerResponse> profile(Authentication authentication) {
        return ResponseEntity.ok(sellerService.getMyProfile(authentication.getName()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<SellerDashboardResponse> dashboard(Authentication authentication) {
        return ResponseEntity.ok(sellerService.getDashboard(authentication.getName()));
    }

    @GetMapping("/products")
    public ResponseEntity<PagedResponse<ProductResponse>> products(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(sellerService.getMyProducts(authentication.getName(), page, size));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductResponse> product(Authentication authentication,
                                                   @PathVariable Long productId) {
        return ResponseEntity.ok(sellerService.getMyProduct(authentication.getName(), productId));
    }

    @PostMapping("/products")
    public ResponseEntity<ProductResponse> createProduct(Authentication authentication,
                                                          @Valid @RequestBody SellerProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sellerService.createProduct(authentication.getName(), request));
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(Authentication authentication,
                                                           @PathVariable Long productId,
                                                           @Valid @RequestBody SellerProductRequest request) {
        return ResponseEntity.ok(sellerService.updateProduct(authentication.getName(), productId, request));
    }

    @PatchMapping("/products/{productId}/stock")
    public ResponseEntity<ProductResponse> updateStock(Authentication authentication,
                                                        @PathVariable Long productId,
                                                        @Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(sellerService.updateStock(authentication.getName(), productId,
                request.getStockQuantity()));
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(Authentication authentication,
                                              @PathVariable Long productId) {
        sellerService.deleteProduct(authentication.getName(), productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<PagedResponse<SellerOrderResponse>> orders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(sellerService.getMyOrders(authentication.getName(), page, size));
    }
}