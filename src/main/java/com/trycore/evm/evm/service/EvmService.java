package com.trycore.evm.evm.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.evm.calculator.EvmCalculator;
import com.trycore.evm.evm.dto.EvmMetricsResponse;

@Service
public class EvmService {

    private final EvmCalculator calculator;

    public EvmService(EvmCalculator calculator) {
        this.calculator = calculator;
    }

    public EvmMetricsResponse calculateForActivity(Activity activity) {
        BigDecimal pv = calculator.plannedValue(activity.getBac(), activity.getPlannedProgressPercentage());
        BigDecimal ev = calculator.earnedValue(activity.getBac(), activity.getActualProgressPercentage());
        return calculator.calculate(activity.getBac(), pv, ev, activity.getActualCost());
    }

    public EvmMetricsResponse consolidate(List<Activity> activities) {
        if (activities.isEmpty()) {
            return calculator.noData();
        }
        BigDecimal totalBac = BigDecimal.ZERO;
        BigDecimal totalPlannedValue = BigDecimal.ZERO;
        BigDecimal totalEarnedValue = BigDecimal.ZERO;
        BigDecimal totalActualCost = BigDecimal.ZERO;
        for (Activity activity : activities) {
            totalBac = totalBac.add(activity.getBac());
            totalPlannedValue = totalPlannedValue.add(
                    calculator.plannedValue(activity.getBac(), activity.getPlannedProgressPercentage()));
            totalEarnedValue = totalEarnedValue.add(
                    calculator.earnedValue(activity.getBac(), activity.getActualProgressPercentage()));
            totalActualCost = totalActualCost.add(activity.getActualCost());
        }
        return calculator.calculate(totalBac, totalPlannedValue, totalEarnedValue, totalActualCost);
    }
}
