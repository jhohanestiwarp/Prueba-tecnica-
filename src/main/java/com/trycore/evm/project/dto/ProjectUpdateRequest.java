package com.trycore.evm.project.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectUpdateRequest(
        @NotBlank(message = "Project name is required")
        @Size(max = 120, message = "Project name must not exceed 120 characters")
        String name,

        @Size(max = 1000, message = "Project description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Cut-off date is required")
        LocalDate cutOffDate) {
}
