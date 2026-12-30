package com.matricverify.dto;

import java.util.UUID;

public class AuthResponse {
    private UUID userId;
    private String token;
    private String message;

    public AuthResponse() {
    }

    public AuthResponse(UUID userId, String token, String message) {
        this.userId = userId;
        this.token = token;
        this.message = message;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
