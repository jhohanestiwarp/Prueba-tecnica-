package com.trycore.evm.evm.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.trycore.evm.evm.dto.EvmMetricsResponse;
import com.trycore.evm.evm.model.CostStatus;
import com.trycore.evm.evm.model.ScheduleStatus;

@Component
public class EvmCalculator {

    private static final int MONEY_SCALE = 2;
    private static final int INDEX_SCALE = 4;
    private static final int INTERNAL_SCALE = 12;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public BigDecimal plannedValue(BigDecimal bac, BigDecimal plannedProgressPercentage) {
        return percentageOf(bac, plannedProgressPercentage);
    }

    public BigDecimal earnedValue(BigDecimal bac, BigDecimal actualProgressPercentage) {
        return percentageOf(bac, actualProgressPercentage);
    }

    public EvmMetricsResponse noData() {
        BigDecimal zero = money(BigDecimal.ZERO);
        return new EvmMetricsResponse(zero, zero, zero, zero, zero, zero,
                null, null, null, null, CostStatus.NO_DATA, ScheduleStatus.NO_DATA);
    }

    public EvmMetricsResponse calculate(BigDecimal bac, BigDecimal pv, BigDecimal ev, BigDecimal ac) {
        BigDecimal bacMoney = money(bac);
        BigDecimal pvMoney = money(pv);
        BigDecimal evMoney = money(ev);
        BigDecimal acMoney = money(ac);

        BigDecimal cv = money(evMoney.subtract(acMoney));
        BigDecimal sv = money(evMoney.subtract(pvMoney));

        BigDecimal cpi;
        CostStatus costStatus;
        if (acMoney.signum() == 0) {
            cpi = null;
            costStatus = CostStatus.NOT_EVALUABLE;
        } else {
            cpi = evMoney.divide(acMoney, INDEX_SCALE, ROUNDING);
            costStatus = classifyCost(cpi);
        }

        BigDecimal spi;
        ScheduleStatus scheduleStatus;
        if (pvMoney.signum() == 0) {
            spi = null;
            scheduleStatus = ScheduleStatus.NOT_EVALUABLE;
        } else {
            spi = evMoney.divide(pvMoney, INDEX_SCALE, ROUNDING);
            scheduleStatus = classifySchedule(spi);
        }

        BigDecimal eac = null;
        BigDecimal vac = null;
        if (acMoney.signum() != 0 && evMoney.signum() != 0) {
            BigDecimal cpiInternal = evMoney.divide(acMoney, INTERNAL_SCALE, ROUNDING);
            eac = bacMoney.divide(cpiInternal, MONEY_SCALE, ROUNDING);
            vac = money(bacMoney.subtract(eac));
        }

        return new EvmMetricsResponse(bacMoney, pvMoney, evMoney, acMoney, cv, sv,
                cpi, spi, eac, vac, costStatus, scheduleStatus);
    }

    private BigDecimal percentageOf(BigDecimal bac, BigDecimal percentage) {
        return bac.multiply(percentage)
                .divide(HUNDRED, INTERNAL_SCALE, ROUNDING)
                .setScale(MONEY_SCALE, ROUNDING);
    }

    private CostStatus classifyCost(BigDecimal cpi) {
        int comparison = cpi.compareTo(BigDecimal.ONE);
        if (comparison > 0) {
            return CostStatus.UNDER_BUDGET;
        }
        if (comparison == 0) {
            return CostStatus.ON_BUDGET;
        }
        return CostStatus.OVER_BUDGET;
    }

    private ScheduleStatus classifySchedule(BigDecimal spi) {
        int comparison = spi.compareTo(BigDecimal.ONE);
        if (comparison > 0) {
            return ScheduleStatus.AHEAD_OF_SCHEDULE;
        }
        if (comparison == 0) {
            return ScheduleStatus.ON_SCHEDULE;
        }
        return ScheduleStatus.BEHIND_SCHEDULE;
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(MONEY_SCALE, ROUNDING);
    }
}
