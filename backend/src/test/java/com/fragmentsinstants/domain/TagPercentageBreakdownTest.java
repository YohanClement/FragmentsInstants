package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class TagPercentageBreakdownTest {
    @Test
    void testTagBreakdown() {
        // Préparer
        Map<Long, BigDecimal> tags = Map.of(
            1L, new BigDecimal("1500"),
            2L, new BigDecimal("4500")
        );

        // Calculer
        Map<Long, BigDecimal> result = TagPercentageBreakdown.apply(tags);

        // Vérifier
        assertThat(result).hasSize(2);
        assertThat(result.get(1L)).isEqualByComparingTo("25");
        assertThat(result.get(2L)).isEqualByComparingTo("75");
    }

    @Test
    void testTagBreakdownRoundToTwoDecimals() {
        // Préparer
        Map<Long, BigDecimal> tags = Map.of(
            1L, new BigDecimal("1500"),
            2L, new BigDecimal("3000")
        );

        // Calculer
        Map<Long, BigDecimal> result = TagPercentageBreakdown.apply(tags);

        // Vérifier
        assertThat(result).hasSize(2);
        assertThat(result.get(1L)).isEqualByComparingTo("33.33");
        assertThat(result.get(2L)).isEqualByComparingTo("66.67");
    }

        @Test
    void testTagBreakdownSumIsZero() {
        // Préparer
        Map<Long, BigDecimal> tags = Map.of(
            1L, BigDecimal.ZERO,
            2L, BigDecimal.ZERO
        );

        // Calculer
        Map<Long, BigDecimal> result = TagPercentageBreakdown.apply(tags);

        // Vérifier
        assertThat(result).hasSize(2);
        assertThat(result.get(1L)).isZero();
        assertThat(result.get(2L)).isZero();
    }
    
}
