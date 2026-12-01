package com.fragmentsinstants.domain;

import java.math.BigDecimal;

public final class TaskWeight {
    private TaskWeight() {}  
    
    public static BigDecimal weight(Integer estimatedMinutes, BigDecimal coefficient){
        BigDecimal taskWeight = BigDecimal.ZERO;
        if (estimatedMinutes != null) {
            taskWeight = coefficient.multiply(BigDecimal.valueOf(estimatedMinutes));
        }       
        return taskWeight;
    }
}
