package com.fragmentsinstants.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public final class WeeklyProgressAverage {
    private WeeklyProgressAverage() {}

    public static Optional<BigDecimal> of(List<DailyWeight> days) {
        BigDecimal total = BigDecimal.ZERO;
        int countedDays = 0;

        for (DailyWeight day : days) {
            if (day.planned().signum() == 0) continue; 
            total = total.add(DailyProgress.percentage(day.finished(), day.planned()));
            countedDays++;
        }

        if (countedDays == 0) return Optional.empty();
        return Optional.of(total.divide(new BigDecimal(countedDays), 2, RoundingMode.HALF_UP));
    }
}
