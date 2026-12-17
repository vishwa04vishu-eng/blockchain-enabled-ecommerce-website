package com.vishwa.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishwa.ecommerce.dto.AuthResponse;
import com.vishwa.ecommerce.dto.LoginRequest;
import com.vishwa.ecommerce.dto.RegisterRequest;
import com.vishwa.ecommerce.dto.SellerApplicationRequest;
import com.vishwa.ecommerce.dto.SellerRegisterRequest;
import com.vishwa.ecommerce.dto.SellerResponse;
import com.vishwa.ecommerce.dto.UserResponse;
import com.vishwa.ecommerce.service.AuthService;
import com.vishwa.ecommerce.service.SellerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SellerService sellerService;

    public AuthController(AuthService authService, SellerService sellerService) {
        this.authService = authService;
        this.sellerService = sellerService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/register/seller")
    public ResponseEntity<SellerResponse> registerSeller(@Valid @RequestBody SellerRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sellerService.register(request));
    }

    @PostMapping("/become-seller")
    public ResponseEntity<SellerResponse> becomeSeller(Authentication authentication,
                                                        @Valid @RequestBody SellerApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sellerService.becomeSeller(authentication.getName(), request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Spring fills "authentication" from the token that our filter verified
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication authentication) {
        return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
    }
}