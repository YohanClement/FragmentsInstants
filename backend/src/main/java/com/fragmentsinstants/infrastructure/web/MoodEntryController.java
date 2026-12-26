package com.fragmentsinstants.infrastructure.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fragmentsinstants.application.MoodEntryService;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.web.dto.MoodEntryDto.MoodEntryRequest;
import com.fragmentsinstants.infrastructure.web.dto.MoodEntryDto.MoodEntryResponse;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/mood-entries")
public class MoodEntryController {
    private final MoodEntryService moodEntryService;

    public MoodEntryController(MoodEntryService moodEntryService){
        this.moodEntryService = moodEntryService;
    }
    
    private MoodEntryResponse toResponse(MoodEntryEntity moodEntry){
        return MoodEntryResponse.from(moodEntry);
    }

    @PutMapping ("/today")
    public MoodEntryResponse saveToday(@Valid @RequestBody MoodEntryRequest moodEntryRequest){
        return toResponse(moodEntryService.saveToday(moodEntryRequest.moodScore(), moodEntryRequest.physicalFatigueScore(), moodEntryRequest.mentalFatigueScore()));
    }

    @GetMapping ("/today")
    public MoodEntryResponse getToday(){
        return moodEntryService.getToday().map(MoodEntryResponse::from)
                .orElse(null);
    }

    @GetMapping
    public List<MoodEntryResponse> getBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return moodEntryService.getBetween(from, to).stream()
                .map(MoodEntryResponse::from)
                .toList();
    }

}
