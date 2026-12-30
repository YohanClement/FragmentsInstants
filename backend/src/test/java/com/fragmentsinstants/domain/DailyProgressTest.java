package com.fragmentsinstants.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

class DailyProgressTest {
    @Test
    void testShouldCalculateProgress(){
        // Préparer
        BigDecimal nbFinishedTaskWeight = new BigDecimal("50");
        BigDecimal nbTotalTasksPlannedTodayWeight = new BigDecimal("200");

        // Calculer
        BigDecimal result = DailyProgress.percentage(nbFinishedTaskWeight, nbTotalTasksPlannedTodayWeight);

        // Vérifier
        assertThat(result).isEqualByComparingTo("25");
    }

    @Test
    void shouldReturnZeroWhenNoTask() {
        // Préparer
        BigDecimal nbFinishedTaskWeight = BigDecimal.ZERO;
        BigDecimal nbTotalTasksPlannedTodayWeight = BigDecimal.ZERO;

        // Calculer
        BigDecimal result = DailyProgress.percentage(nbFinishedTaskWeight, nbTotalTasksPlannedTodayWeight);

        // Vérifier
        assertThat(result).isZero();
    }

    @Test
    void testShouldRoundToTwoDecimals(){
        // Préparer
        BigDecimal nbFinishedTaskWeight = new BigDecimal("1");
        BigDecimal nbTotalTasksPlannedTodayWeight = new BigDecimal("6");

        // Calculer
        BigDecimal result = DailyProgress.percentage(nbFinishedTaskWeight, nbTotalTasksPlannedTodayWeight);

        // Vérifier
        assertThat(result).isEqualByComparingTo("16.67");
    }
}
