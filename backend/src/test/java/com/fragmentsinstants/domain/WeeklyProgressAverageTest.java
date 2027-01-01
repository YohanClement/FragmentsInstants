package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class WeeklyProgressAverageTest {
     private static DailyWeight day(String done, String planned) {
        return new DailyWeight(new BigDecimal(done), new BigDecimal(planned));
    }

    @Test
    void averagesTheDaysAndSkipsRestDays() {
        var days = List.of(
                day("10", "10"),  // 100 %
                day("5", "10"),   // 50 %
                day("0", "0"),    // 
                day("0", "8"));   // 0 %
        var result = WeeklyProgressAverage.of(days);

        assertThat(result.orElseThrow()).isEqualByComparingTo("50");
    }

    @Test
    void roundsToTwoDecimals() {
        var days = List.of(day("10", "10"), day("0", "10"), day("0", "10"));

        var result = WeeklyProgressAverage.of(days);

        assertThat(result.orElseThrow()).isEqualByComparingTo("33.33");
    }

    @Test
    void returnsNothingWhenNoDayCounts() {
        var result = WeeklyProgressAverage.of(List.of(day("0", "0")));

        assertThat(result).isEmpty();
    }
}
