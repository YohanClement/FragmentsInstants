package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RemainingTimeTest {
    @Test
    void testRemainingTime(){
        Integer estimatedTimeMinutes = 30;
        Integer realTimeMinutes = 25;
        Integer remain = RemainingTime.computeRemaining(estimatedTimeMinutes, realTimeMinutes);
        assertThat(remain).isEqualTo(5);
    }

    @Test
    void testRemainingTimeEqualsZero(){
        Integer estimatedTimeMinutes = 30;
        Integer realTimeMinutes = 30;
        Integer remain = RemainingTime.computeRemaining(estimatedTimeMinutes, realTimeMinutes);

        assertThat(remain).isEqualTo(0);
    }

    @Test
    void testRealTimeExceedEstimated(){
        Integer estimatedTimeMinutes = 25;
        Integer realTimeMinutes = 30;
        Integer remain = RemainingTime.computeRemaining(estimatedTimeMinutes, realTimeMinutes);

        assertThat(remain).isEqualTo(0);
    }

    @Test
    void testRealTimeEqualsZero(){
        Integer estimatedTimeMinutes = 25;
        Integer realTimeMinutes = 0;
        Integer remain = RemainingTime.computeRemaining(estimatedTimeMinutes, realTimeMinutes);

        assertThat(remain).isEqualTo(25);
    }

    @Test
    void testEstimatedTimeisNull(){
        Integer estimatedTimeMinutes = null;
        Integer realTimeMinutes = 0;
        Integer remain = RemainingTime.computeRemaining(estimatedTimeMinutes, realTimeMinutes);

        assertThat(remain).isEqualTo(0);
    }
    
}
