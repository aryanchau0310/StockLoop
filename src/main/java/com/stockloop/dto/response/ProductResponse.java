package com.stockloop.dto.response;

public record ProductResponse(
    Long id,
    String productName,
    String brand,
    String category,
    String unit,
    String barcode
) {}