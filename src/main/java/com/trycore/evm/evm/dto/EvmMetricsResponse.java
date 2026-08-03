package com.trycore.evm.evm.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.trycore.evm.evm.model.CostStatus;
import com.trycore.evm.evm.model.ScheduleStatus;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record EvmMetricsResponse(
        BigDecimal bac,
        BigDecimal pv,
        BigDecimal ev,
        BigDecimal ac,
        BigDecimal cv,
        BigDecimal sv,
        BigDecimal cpi,
        BigDecimal spi,
        BigDecimal eac,
        BigDecimal vac,
        CostStatus costStatus,
        ScheduleStatus scheduleStatus) {
}
