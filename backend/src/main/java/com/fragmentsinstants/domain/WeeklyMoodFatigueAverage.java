package com.fragmentsinstants.domain;

import java.util.List;
import java.util.Optional;

public final class WeeklyMoodFatigueAverage {
    private WeeklyMoodFatigueAverage(){}

    public static Optional<GlobalAverageMood> of(List<MoodSummary> reviews) {
        if(reviews.isEmpty()) return Optional.empty();
        double moodAverage = reviews.stream()
                .mapToInt(MoodSummary:: moodScore)
                .average()
                .orElseThrow();

        double physicalFatigueAverage = reviews.stream()
                .mapToInt(MoodSummary:: physicalFatigueScore)
                .average()
                .orElseThrow();

        double mentalFatigueAverage = reviews.stream()
                .mapToInt(MoodSummary:: mentalFatigueScore)
                .average()
                .orElseThrow();
        
        return Optional.of(new GlobalAverageMood(moodAverage, physicalFatigueAverage, mentalFatigueAverage));
    }
    
}
