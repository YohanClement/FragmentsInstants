package com.fragmentsinstants.domain;

import java.util.List;

public final class PomodoroDailyCount {
    private PomodoroDailyCount() {}

    public static int count(List<SessionSummary> list){
        int count = 0;
        
        for (SessionSummary sessionSummary : list) {
            if(sessionSummary.status() == CompletionStatus.TERMINEE &&
                sessionSummary.mode() == Mode.FOCUS){
                    count += 1;
            }
        }
        return count;
    }
    
}
