package com.stockloop.dto.response;

public record AdminOverviewResponse(
    long totalUsers,
    long totalSellers,
    long totalBuyers,
    long totalShops,
    long totalProducts,
    long totalTransfers,
    long completedTransfers,
    long pendingTransfers
) {}