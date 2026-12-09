package com.fragmentsinstants.domain;

import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class TaskWeightTest {
    @Test
    void testTaskWeightEstDureeFoisCoefficient() {
        Integer estimatedMinutes = 60;
        BigDecimal coefficient = new BigDecimal("0.5");
        BigDecimal weight = TaskWeight.weight(estimatedMinutes, coefficient);
        
        assertThat(weight).isEqualByComparingTo("30");
    }

    @Test
    void testTaskWeightDureeEstZero() {
        Integer estimatedMinutes = 0;
        BigDecimal coefficient = new BigDecimal("0.5");
        BigDecimal weight = TaskWeight.weight(estimatedMinutes, coefficient);
        
        assertThat(weight).isEqualByComparingTo("0");
    }

    @Test
    void testTaskWeightDureeEstNull() {
        Integer estimatedMinutes = null;
        BigDecimal coefficient = new BigDecimal("0.5");
        BigDecimal weight = TaskWeight.weight(estimatedMinutes, coefficient);
        
        assertThat(weight).isEqualByComparingTo("0");
    }

    @Test
    void testTaskWeightDecimalResult() {
        Integer estimatedMinutes = 25;
        BigDecimal coefficient = new BigDecimal("1.25");
        BigDecimal weight = TaskWeight.weight(estimatedMinutes, coefficient);
        
        assertThat(weight).isEqualByComparingTo("31.25");
    }
}
