package com.trycore.evm.dashboard.dto;

import java.time.LocalDate;
import java.util.List;

import com.trycore.evm.evm.dto.EvmMetricsResponse;

public record ProjectDashboardResponse(
        ProjectSummary project,
        EvmMetricsResponse summary,
        List<ActivityEvmResponse> activities) {

    public record ProjectSummary(
            Long id,
            String name,
            String description,
            LocalDate cutOffDate) {
    }
}
