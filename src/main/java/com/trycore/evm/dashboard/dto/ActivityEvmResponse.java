package com.trycore.evm.dashboard.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.trycore.evm.evm.model.CostStatus;
import com.trycore.evm.evm.model.ScheduleStatus;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ActivityEvmResponse(
        Long id,
        Long projectId,
        String name,
        BigDecimal bac,
        BigDecimal plannedProgressPercentage,
        BigDecimal actualProgressPercentage,
        BigDecimal actualCost,
        BigDecimal pv,
        BigDecimal ev,
        BigDecimal cv,
        BigDecimal sv,
        BigDecimal cpi,
        BigDecimal spi,
        BigDecimal eac,
        BigDecimal vac,
        CostStatus costStatus,
        ScheduleStatus scheduleStatus) {
}
