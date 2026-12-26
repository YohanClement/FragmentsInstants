package com.fragmentsinstants.infrastructure.web.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;

import jakarta.validation.constraints.NotNull;

public class MoodEntryDto {
    private MoodEntryDto(){}

    public record MoodEntryRequest(
        @NotNull Integer moodScore,
        @NotNull Integer physicalFatigueScore,
        @NotNull Integer mentalFatigueScore
    ){}

    public record MoodEntryResponse(Long id, LocalDate date, Integer moodScore, Integer physicalFatigueScore, Integer mentalFatigueScore, Instant updatedAt){
        public static MoodEntryResponse from(MoodEntryEntity moodEntry){
            return new MoodEntryResponse(
                moodEntry.getId(),
                moodEntry.getDate(),
                moodEntry.getMoodScore(),
                moodEntry.getPhysicalFatigueScore(),
                moodEntry.getMentalFatigueScore(),
                moodEntry.getUpdatedAt()
            );
        }
    }
    
}
