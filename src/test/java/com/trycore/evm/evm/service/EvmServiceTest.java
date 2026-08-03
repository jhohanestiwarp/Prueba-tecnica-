package com.trycore.evm.evm.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.evm.calculator.EvmCalculator;
import com.trycore.evm.evm.dto.EvmMetricsResponse;
import com.trycore.evm.evm.model.CostStatus;
import com.trycore.evm.evm.model.ScheduleStatus;

class EvmServiceTest {

    private final EvmService evmService = new EvmService(new EvmCalculator());

    @Test
    void calculateForActivityDerivesMetricsFromProgress() {
        Activity activity = activity("1000.00", "40.00", "25.00", "300.00");

        EvmMetricsResponse metrics = evmService.calculateForActivity(activity);

        assertThat(metrics.pv()).isEqualByComparingTo("400.00");
        assertThat(metrics.ev()).isEqualByComparingTo("250.00");
        assertThat(metrics.cv()).isEqualByComparingTo("-50.00");
        assertThat(metrics.sv()).isEqualByComparingTo("-150.00");
        assertThat(metrics.cpi()).isEqualByComparingTo("0.8333");
        assertThat(metrics.spi()).isEqualByComparingTo("0.6250");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.OVER_BUDGET);
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.BEHIND_SCHEDULE);
    }

    @Test
    void consolidateSumsBudgetsAndDerivesMetricsFromTotals() {
        Activity first = activity("1000.00", "50.00", "50.00", "400.00");
        Activity second = activity("2000.00", "25.00", "20.00", "500.00");
        Activity third = activity("500.00", "100.00", "80.00", "300.00");

        EvmMetricsResponse metrics = evmService.consolidate(List.of(first, second, third));

        // BAC = 3500; PV = 500 + 500 + 500 = 1500; EV = 500 + 400 + 400 = 1300; AC = 1200
        assertThat(metrics.bac()).isEqualByComparingTo("3500.00");
        assertThat(metrics.pv()).isEqualByComparingTo("1500.00");
        assertThat(metrics.ev()).isEqualByComparingTo("1300.00");
        assertThat(metrics.ac()).isEqualByComparingTo("1200.00");
        assertThat(metrics.cv()).isEqualByComparingTo("100.00");
        assertThat(metrics.sv()).isEqualByComparingTo("-200.00");
        // CPI = 1300 / 1200 = 1.0833; SPI = 1300 / 1500 = 0.8667
        assertThat(metrics.cpi()).isEqualByComparingTo("1.0833");
        assertThat(metrics.spi()).isEqualByComparingTo("0.8667");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.UNDER_BUDGET);
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.BEHIND_SCHEDULE);
    }

    @Test
    void consolidateDoesNotAverageIndices() {
        // Individual CPIs are 2.0 and 0.5 (average would be 1.25),
        // but the aggregate CPI must be totalEV / totalAC.
        Activity efficient = activity("1000.00", "100.00", "100.00", "500.00");
        Activity inefficient = activity("1000.00", "100.00", "100.00", "2000.00");

        EvmMetricsResponse metrics = evmService.consolidate(List.of(efficient, inefficient));

        // totalEV = 2000; totalAC = 2500; totalPV = 2000
        assertThat(metrics.cpi()).isEqualByComparingTo("0.8000");
        assertThat(metrics.spi()).isEqualByComparingTo("1.0000");
    }

    @Test
    void consolidateWithNoActivitiesReturnsNoData() {
        EvmMetricsResponse metrics = evmService.consolidate(List.of());

        assertThat(metrics.bac()).isEqualByComparingTo("0.00");
        assertThat(metrics.cpi()).isNull();
        assertThat(metrics.spi()).isNull();
        assertThat(metrics.eac()).isNull();
        assertThat(metrics.vac()).isNull();
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.NO_DATA);
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.NO_DATA);
    }

    private Activity activity(String bac, String plannedProgress, String actualProgress, String actualCost) {
        Activity activity = new Activity();
        activity.setBac(new BigDecimal(bac));
        activity.setPlannedProgressPercentage(new BigDecimal(plannedProgress));
        activity.setActualProgressPercentage(new BigDecimal(actualProgress));
        activity.setActualCost(new BigDecimal(actualCost));
        return activity;
    }
}
