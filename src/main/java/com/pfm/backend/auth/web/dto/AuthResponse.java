package com.pfm.backend.auth.web.dto;

public record AuthResponse(String token, UserResponse user) {
}
