
package com.stockloop.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OfferRequest(

    @NotNull
    Long matchId,

    @NotNull
    @Positive
    Integer quantity,

    @NotNull
    @DecimalMin("0.01")
    BigDecimal unitPrice

) {}
