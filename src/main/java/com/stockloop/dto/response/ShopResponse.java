package com.stockloop.dto.response;

public record ShopResponse(
    Long id,
    Long ownerId,
    String shopName,
    String address
) {}