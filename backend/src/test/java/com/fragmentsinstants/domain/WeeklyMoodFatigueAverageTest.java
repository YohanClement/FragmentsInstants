package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class WeeklyMoodFatigueAverageTest {
    @Test
    void testAverage(){
        // Préparer
        var reviews = List.of(
                new MoodSummary(4, 2, 1),
                new MoodSummary(5, 4, 2));

        // Calculer
        var result =  WeeklyMoodFatigueAverage.of(reviews);

        // Vérifier
        assertThat(result).contains(new GlobalAverageMood(4.5, 3.0, 1.5));
    }

        @Test
    void testAverageEmpty(){
        // Préparer
        List<MoodSummary> reviews = List.of();

        // Calculer
        var result =  WeeklyMoodFatigueAverage.of(reviews);

        // Vérifier
        assertThat(result).isEmpty();
    }
    
    
}
