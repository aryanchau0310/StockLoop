package com.stockloop.dto.response;

import java.math.BigDecimal;

public record ShopAnalyticsResponse(
    Integer totalProducts,
    Integer totalStockUnits,
    Integer surplusUnits,
    Integer reservedUnits,
    Integer completedTransfers,
    BigDecimal totalSalesValue,
    BigDecimal totalSavingsValue
) {}