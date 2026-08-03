package com.trycore.evm.evm.calculator;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.trycore.evm.evm.dto.EvmMetricsResponse;
import com.trycore.evm.evm.model.CostStatus;
import com.trycore.evm.evm.model.ScheduleStatus;

class EvmCalculatorTest {

    private final EvmCalculator calculator = new EvmCalculator();

    @Test
    void plannedValueComputesPercentageOfBac() {
        BigDecimal pv = calculator.plannedValue(new BigDecimal("1000.00"), new BigDecimal("40.00"));

        assertThat(pv).isEqualByComparingTo("400.00");
    }

    @Test
    void earnedValueComputesPercentageOfBac() {
        BigDecimal ev = calculator.earnedValue(new BigDecimal("1000.00"), new BigDecimal("25.00"));

        assertThat(ev).isEqualByComparingTo("250.00");
    }

    @Test
    void plannedValueRoundsToTwoDecimalsHalfUp() {
        BigDecimal pv = calculator.plannedValue(new BigDecimal("333.33"), new BigDecimal("33.33"));

        // 333.33 * 33.33 / 100 = 111.100889 -> 111.10
        assertThat(pv).isEqualByComparingTo("111.10");
    }

    @Test
    void underBudgetWhenCpiGreaterThanOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("500.00"), new BigDecimal("400.00"));

        assertThat(metrics.cpi()).isEqualByComparingTo("1.2500");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.UNDER_BUDGET);
        assertThat(metrics.cv()).isEqualByComparingTo("100.00");
    }

    @Test
    void overBudgetWhenCpiLessThanOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("400.00"), new BigDecimal("500.00"));

        assertThat(metrics.cpi()).isEqualByComparingTo("0.8000");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.OVER_BUDGET);
        assertThat(metrics.cv()).isEqualByComparingTo("-100.00");
    }

    @Test
    void onBudgetWhenCpiEqualsOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("500.00"), new BigDecimal("500.00"));

        assertThat(metrics.cpi()).isEqualByComparingTo("1.0000");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.ON_BUDGET);
    }

    @Test
    void aheadOfScheduleWhenSpiGreaterThanOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("400.00"),
                new BigDecimal("500.00"), new BigDecimal("500.00"));

        assertThat(metrics.spi()).isEqualByComparingTo("1.2500");
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.AHEAD_OF_SCHEDULE);
        assertThat(metrics.sv()).isEqualByComparingTo("100.00");
    }

    @Test
    void behindScheduleWhenSpiLessThanOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("400.00"), new BigDecimal("400.00"));

        assertThat(metrics.spi()).isEqualByComparingTo("0.8000");
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.BEHIND_SCHEDULE);
        assertThat(metrics.sv()).isEqualByComparingTo("-100.00");
    }

    @Test
    void onScheduleWhenSpiEqualsOne() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("500.00"), new BigDecimal("500.00"));

        assertThat(metrics.spi()).isEqualByComparingTo("1.0000");
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.ON_SCHEDULE);
    }

    @Test
    void actualCostZeroMakesCostNotEvaluableAndEacNull() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("300.00"), BigDecimal.ZERO);

        assertThat(metrics.cpi()).isNull();
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.NOT_EVALUABLE);
        assertThat(metrics.eac()).isNull();
        assertThat(metrics.vac()).isNull();
    }

    @Test
    void plannedValueZeroMakesScheduleNotEvaluable() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), BigDecimal.ZERO,
                new BigDecimal("300.00"), new BigDecimal("250.00"));

        assertThat(metrics.spi()).isNull();
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.NOT_EVALUABLE);
    }

    @Test
    void zeroActualProgressWithZeroActualCostIsNotEvaluableOnCost() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                BigDecimal.ZERO, BigDecimal.ZERO);

        assertThat(metrics.cpi()).isNull();
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.NOT_EVALUABLE);
        assertThat(metrics.eac()).isNull();
        assertThat(metrics.vac()).isNull();
        assertThat(metrics.spi()).isEqualByComparingTo("0.0000");
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.BEHIND_SCHEDULE);
    }

    @Test
    void zeroActualProgressWithPositiveActualCostGivesCpiZeroAndEacNull() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                BigDecimal.ZERO, new BigDecimal("100.00"));

        assertThat(metrics.cpi()).isEqualByComparingTo("0.0000");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.OVER_BUDGET);
        assertThat(metrics.eac()).isNull();
        assertThat(metrics.vac()).isNull();
    }

    @Test
    void cpiRoundsToFourDecimalsAndEacToTwoDecimals() {
        EvmMetricsResponse metrics = calculator.calculate(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("100.00"), new BigDecimal("30.00"));

        // CPI = 100 / 30 = 3.33333... -> 3.3333
        assertThat(metrics.cpi()).isEqualByComparingTo("3.3333");
        // EAC = BAC / CPI = 1000 / (100/30) = 300.00
        assertThat(metrics.eac()).isEqualByComparingTo("300.00");
        assertThat(metrics.vac()).isEqualByComparingTo("700.00");
    }

    @Test
    void fullProgressOnBudgetAndOnSchedule() {
        BigDecimal bac = new BigDecimal("1000.00");
        BigDecimal pv = calculator.plannedValue(bac, new BigDecimal("100.00"));
        BigDecimal ev = calculator.earnedValue(bac, new BigDecimal("100.00"));

        EvmMetricsResponse metrics = calculator.calculate(bac, pv, ev, new BigDecimal("1000.00"));

        assertThat(metrics.pv()).isEqualByComparingTo("1000.00");
        assertThat(metrics.ev()).isEqualByComparingTo("1000.00");
        assertThat(metrics.cpi()).isEqualByComparingTo("1.0000");
        assertThat(metrics.spi()).isEqualByComparingTo("1.0000");
        assertThat(metrics.eac()).isEqualByComparingTo("1000.00");
        assertThat(metrics.vac()).isEqualByComparingTo("0.00");
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.ON_BUDGET);
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.ON_SCHEDULE);
    }

    @Test
    void noDataReturnsZeroMoneyAndNullIndices() {
        EvmMetricsResponse metrics = calculator.noData();

        assertThat(metrics.bac()).isEqualByComparingTo("0.00");
        assertThat(metrics.pv()).isEqualByComparingTo("0.00");
        assertThat(metrics.ev()).isEqualByComparingTo("0.00");
        assertThat(metrics.ac()).isEqualByComparingTo("0.00");
        assertThat(metrics.cv()).isEqualByComparingTo("0.00");
        assertThat(metrics.sv()).isEqualByComparingTo("0.00");
        assertThat(metrics.cpi()).isNull();
        assertThat(metrics.spi()).isNull();
        assertThat(metrics.eac()).isNull();
        assertThat(metrics.vac()).isNull();
        assertThat(metrics.costStatus()).isEqualTo(CostStatus.NO_DATA);
        assertThat(metrics.scheduleStatus()).isEqualTo(ScheduleStatus.NO_DATA);
    }
}
