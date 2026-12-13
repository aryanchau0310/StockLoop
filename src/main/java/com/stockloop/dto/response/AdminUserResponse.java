package com.stockloop.dto.response;

import java.time.LocalDateTime;

public record AdminUserResponse(
    Long id,
    String name,
    String email,
    String role,
    boolean active,
    LocalDateTime createdAt
) {}