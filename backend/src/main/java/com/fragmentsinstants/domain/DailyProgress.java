package com.fragmentsinstants.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DailyProgress {
    private DailyProgress(){}

    public static BigDecimal percentage(BigDecimal nbFinishedTaskWeight, BigDecimal nbTotalTasksPlannedTodayWeight){
       if(nbTotalTasksPlannedTodayWeight.signum() == 0) return BigDecimal.ZERO;
        return nbFinishedTaskWeight.multiply(new BigDecimal("100")).divide(nbTotalTasksPlannedTodayWeight, 2, RoundingMode.HALF_UP);
    }
    
}
