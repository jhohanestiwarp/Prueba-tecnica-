package com.trycore.evm.activity.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ActivityResponse(
        Long id,
        Long projectId,
        String name,
        BigDecimal bac,
        BigDecimal plannedProgressPercentage,
        BigDecimal actualProgressPercentage,
        BigDecimal actualCost,
        Instant createdAt,
        Instant updatedAt) {
}
