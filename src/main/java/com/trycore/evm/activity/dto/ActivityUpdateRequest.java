package com.trycore.evm.activity.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ActivityUpdateRequest(
        @NotBlank(message = "Activity name is required")
        @Size(max = 120, message = "Activity name must not exceed 120 characters")
        String name,

        @NotNull(message = "BAC is required")
        @DecimalMin(value = "0.01", message = "BAC must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "BAC must have at most 17 integer digits and 2 decimals")
        BigDecimal bac,

        @NotNull(message = "Planned progress percentage is required")
        @DecimalMin(value = "0.00", message = "Planned progress percentage must be at least 0.00")
        @DecimalMax(value = "100.00", message = "Planned progress percentage must not exceed 100.00")
        @Digits(integer = 3, fraction = 2, message = "Planned progress percentage must have at most 3 integer digits and 2 decimals")
        BigDecimal plannedProgressPercentage,

        @NotNull(message = "Actual progress percentage is required")
        @DecimalMin(value = "0.00", message = "Actual progress percentage must be at least 0.00")
        @DecimalMax(value = "100.00", message = "Actual progress percentage must not exceed 100.00")
        @Digits(integer = 3, fraction = 2, message = "Actual progress percentage must have at most 3 integer digits and 2 decimals")
        BigDecimal actualProgressPercentage,

        @NotNull(message = "Actual cost is required")
        @DecimalMin(value = "0.00", message = "Actual cost must be zero or greater")
        @Digits(integer = 17, fraction = 2, message = "Actual cost must have at most 17 integer digits and 2 decimals")
        BigDecimal actualCost) {
}
