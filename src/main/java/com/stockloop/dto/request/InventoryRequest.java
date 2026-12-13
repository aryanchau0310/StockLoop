package com.stockloop.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import com.stockloop.enums.ConditionStatus;

public record InventoryRequest(

    @NotNull
    Long productId,

    @NotNull
    @Positive
    Integer quantity,

    @NotNull
    @PositiveOrZero
    Integer surplusQuantity,

    @NotNull
    @PositiveOrZero
    BigDecimal purchasePrice,

    @NotNull
    @Positive
    BigDecimal sellingPrice,

    LocalDate expiryDate,

    @NotNull
    ConditionStatus conditionStatus

) {}