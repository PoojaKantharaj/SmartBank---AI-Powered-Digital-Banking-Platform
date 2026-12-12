package com.smartbank.auth.controller;

import com.smartbank.auth.dto.request.LoginRequest;
import com.smartbank.auth.dto.request.RegisterRequest;
import com.smartbank.auth.dto.response.LoginResponse;
import com.smartbank.auth.dto.response.RegisterResponse;
import com.smartbank.auth.dto.response.UserProfileResponse;
import com.smartbank.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getCurrentUser(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        UserProfileResponse response = authService.getCurrentUser(userId);
        return ResponseEntity.ok(response);
    }
}
