package com.stockloop.dto.response;

import java.time.LocalDateTime;

public record AIRecommendationResponse(
    Long id,
    Long inventoryId,
    String recommendationType,
    String recommendationText,
    Double confidence,
    String modelName,
    LocalDateTime createdAt
) {}