package com.fragmentsinstants.domain;

public final class RemainingTime {
    private RemainingTime(){}

    public static Integer computeRemaining(Integer estimatedMinutes, Integer realMinutes){
        Integer remainingTime;
        if(estimatedMinutes == null){
            remainingTime = 0;
        } else {
            remainingTime = Integer.max(0, estimatedMinutes - realMinutes);
        }
        return remainingTime;
    }
    
}
