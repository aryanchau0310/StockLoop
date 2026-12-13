package com.stockloop.dto.response;

public record AuthResponse(
    String token,
    String tokenType,
    Long userId,
    String name,
    String email,
    String role,
    Long shopId,
    String shopName
) {}