package com.fragmentsinstants.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public final class TagPercentageBreakdown {
    private TagPercentageBreakdown(){}
    private static final BigDecimal HEAVY_LIMIT = new BigDecimal("0");

    public static Map<Long, BigDecimal> apply(Map<Long, BigDecimal> tags){
        BigDecimal totalTime = BigDecimal.ZERO;
        for (BigDecimal tagTime : tags.values()) {
            totalTime = totalTime.add(tagTime);
        }

        Map<Long, BigDecimal> result = new HashMap<>();
        for(Map.Entry<Long, BigDecimal> entry : tags.entrySet()){
            BigDecimal time;
            if(totalTime.compareTo(HEAVY_LIMIT) > 0) {
                time = entry.getValue().multiply(new BigDecimal("100")).divide(totalTime, 2, RoundingMode.HALF_UP);
            } else {
                time = BigDecimal.ZERO;
            }
            result.put(entry.getKey(), time);
        }
        return result;

    }
    
}
