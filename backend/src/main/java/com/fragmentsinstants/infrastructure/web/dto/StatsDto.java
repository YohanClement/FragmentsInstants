package com.fragmentsinstants.infrastructure.web.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;

public class StatsDto {
    private StatsDto(){}

    public record Measure(LocalDate date, int value) {}

    // Toutes les courbes
    public record MoodFatigueTrendResponse(List<Measure> mood, List<Measure> physicalFatigue, List<Measure> mentalFatigue) {

        public static MoodFatigueTrendResponse from(List<MoodEntryEntity> entries) {
            List<Measure> mood = new ArrayList<>();
            List<Measure> physicalFatigue = new ArrayList<>();
            List<Measure> mentalFatigue = new ArrayList<>();

            for (MoodEntryEntity entry : entries) {
                mood.add(new Measure(entry.getDate(), entry.getMoodScore()));
                physicalFatigue.add(new Measure(entry.getDate(), entry.getPhysicalFatigueScore()));
                mentalFatigue.add(new Measure(entry.getDate(), entry.getMentalFatigueScore()));
            }
            return new MoodFatigueTrendResponse(mood, physicalFatigue, mentalFatigue);
        }
    } 
}
