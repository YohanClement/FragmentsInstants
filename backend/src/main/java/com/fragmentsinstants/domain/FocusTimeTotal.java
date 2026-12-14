package com.fragmentsinstants.domain;

import java.util.List;

public final class FocusTimeTotal {
    private FocusTimeTotal(){}

    private static final int MIN_DURATION_SECONDS = 60;

    public static int sum(List<SessionSummary> list){
        int total = 0;
        //if(list.isEmpty()) return total; redondant
        for (SessionSummary sessionSummary : list) {
            if(sessionSummary.mode() == Mode.FOCUS && 
            sessionSummary.actualDurationSeconds() >= MIN_DURATION_SECONDS) {
                total += sessionSummary.actualDurationSeconds();
            }
        }
        return total;
    }
    
}
