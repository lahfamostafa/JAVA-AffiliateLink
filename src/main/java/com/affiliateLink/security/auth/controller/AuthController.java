package com.affiliateLink.security.auth.controller;

import com.affiliateLink.security.auth.dto.LoginRequest;
import com.affiliateLink.security.auth.dto.LoginResponse;
import com.affiliateLink.security.auth.dto.LogoutRequest;
import com.affiliateLink.security.auth.dto.RefreshRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.affiliateLink.profile.dto.AdvertiserRequest;
import com.affiliateLink.profile.dto.PublisherRequest;
import com.affiliateLink.security.auth.dto.RegisterResponse;
import com.affiliateLink.security.auth.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/advertiser")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse registerAdvertiser(
            @Valid @RequestBody AdvertiserRequest request) {
        return authService.registerAdvertiser(request);
    }

    @PostMapping("/register/publisher")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse registerPublisher(
            @Valid @RequestBody PublisherRequest request) {
        return authService.registerPublisher(request);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(
                authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());

        return ResponseEntity.noContent().build();
    }
}