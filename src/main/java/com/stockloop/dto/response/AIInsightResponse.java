
package com.stockloop.dto.response;

import java.time.LocalDateTime;

public record AIInsightResponse(
        String insightType,
        String provider,
        String modelName,
        String analysis,
        LocalDateTime generatedAt
) {}
