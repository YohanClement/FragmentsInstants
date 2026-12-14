package com.fragmentsinstants.domain;

public final class PomodorosBeforeLongBreak {
    private PomodorosBeforeLongBreak(){}

    public static RemainingPomodoro remaining(int count, int threshold){
        int modulo = count % threshold;
        if(count > 0 && modulo == 0) {
            return new RemainingPomodoro(0, NextBreakType.LONGUE);           
        } else {
            return  new RemainingPomodoro(threshold - modulo, NextBreakType.COURTE);
        }
    }
    
}
