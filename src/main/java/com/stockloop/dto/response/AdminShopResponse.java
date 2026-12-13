package com.stockloop.dto.response;

import java.time.LocalDateTime;

public record AdminShopResponse(
    Long id,
    String shopName,
    String ownerName,
    String ownerEmail,
    String phone,
    String address,
    String city,
    LocalDateTime createdAt
) {}