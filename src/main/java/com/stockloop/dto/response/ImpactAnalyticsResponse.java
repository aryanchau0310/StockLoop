package com.stockloop.dto.response;

import java.math.BigDecimal;

public record ImpactAnalyticsResponse(
    Integer rescuedUnits,
    Integer completedTransfers,
    Integer participatingShops,
    BigDecimal totalTransactionValue
) {}