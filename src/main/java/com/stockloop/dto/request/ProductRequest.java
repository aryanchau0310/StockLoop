package com.stockloop.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ProductRequest(

    @NotBlank
    String productName,

    String brand,

    @NotBlank
    String category,

    @NotBlank
    String unit,

    String barcode

) {}