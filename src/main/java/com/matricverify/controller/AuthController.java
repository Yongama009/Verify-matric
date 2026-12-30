package com.matricverify.controller;

import com.matricverify.dto.AuthResponse;
import com.matricverify.dto.LoginRequest;
import com.matricverify.dto.RegisterRequest;
import com.matricverify.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/otp")
    public ResponseEntity<Map<String, String>> sendOtp(
            @Valid @RequestBody LoginRequest request) {
        authService.sendOtp(request.getIdNumber());
        return ResponseEntity.ok(Map.of("message",
                "If the ID number is registered, an OTP has been sent"));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }
}