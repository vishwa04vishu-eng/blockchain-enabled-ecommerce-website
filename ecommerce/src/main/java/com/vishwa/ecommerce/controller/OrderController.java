package com.vishwa.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.CheckoutRequest;
import com.vishwa.ecommerce.dto.OrderResponse;
import com.vishwa.ecommerce.dto.OrderSummaryResponse;
import com.vishwa.ecommerce.dto.PagedResponse;
import com.vishwa.ecommerce.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(Authentication authentication,
                                                  @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.checkout(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<OrderSummaryResponse>> myOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getMyOrders(authentication.getName(), page, size));
    }

    @GetMapping("/{orderNumber}")
    public ResponseEntity<OrderResponse> myOrder(Authentication authentication,
                                                 @PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getMyOrder(authentication.getName(), orderNumber));
    }

    @PostMapping("/{orderNumber}/cancel")
    public ResponseEntity<OrderResponse> cancel(Authentication authentication,
                                                @PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.cancelMyOrder(authentication.getName(), orderNumber));
    }
}