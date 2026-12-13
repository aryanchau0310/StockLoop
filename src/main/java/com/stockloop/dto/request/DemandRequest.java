
package com.stockloop.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;

public record DemandRequest(

    @NotNull
    Long productId,

    @NotNull
    @Positive
    Integer requiredQuantity,

    @NotNull
    @DecimalMin("0.01")
    BigDecimal maxPrice

) {}
