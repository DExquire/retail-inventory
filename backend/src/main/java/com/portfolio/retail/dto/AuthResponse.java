package com.portfolio.retail.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {}
