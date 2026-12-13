package com.stockloop.dto.response;

import java.math.BigDecimal;

public record AdminAnalyticsResponse(
    Integer totalUsers,
    Integer totalShops,
    Integer totalProducts,
    Integer totalInventoryUnits,
    Integer totalMatches,
    Integer totalOffers,
    Integer completedTransfers,
    BigDecimal totalTransactionValue
) {}