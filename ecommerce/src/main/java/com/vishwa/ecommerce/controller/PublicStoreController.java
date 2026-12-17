package com.vishwa.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.dto.ProductResponse;
import com.vishwa.ecommerce.dto.SellerResponse;
import com.vishwa.ecommerce.service.SellerService;

@RestController
@RequestMapping("/api/sellers")
public class PublicStoreController {

    private final SellerService sellerService;

    public PublicStoreController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @GetMapping
    public ResponseEntity<List<SellerResponse>> stores() {
        return ResponseEntity.ok(sellerService.getActiveStores());
    }

    @GetMapping("/{sellerId}")
    public ResponseEntity<SellerResponse> store(@PathVariable Long sellerId) {
        return ResponseEntity.ok(sellerService.getPublicStore(sellerId));
    }

    @GetMapping("/{sellerId}/products")
    public ResponseEntity<PagedResponse<ProductResponse>> products(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(sellerService.getPublicStoreProducts(sellerId, page, size));
    }
}