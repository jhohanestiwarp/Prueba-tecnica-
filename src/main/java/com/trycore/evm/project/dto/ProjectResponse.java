package com.trycore.evm.project.dto;

import java.time.Instant;
import java.time.LocalDate;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        LocalDate cutOffDate,
        Instant createdAt,
        Instant updatedAt) {
}
