package com.fragmentsinstants.infrastructure.web;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.fragmentsinstants.application.DailyCompletedTasks;
import com.fragmentsinstants.application.DailyFocus;
import com.fragmentsinstants.application.StatsService;
import com.fragmentsinstants.application.TagBreakdown;
import com.fragmentsinstants.infrastructure.web.dto.StatsDto.MoodFatigueTrendResponse;

@RestController
@RequestMapping("/stats")
public class StatsController {
    private final StatsService statsService;

    public StatsController(StatsService statsService){
        this.statsService = statsService;
    }

    @GetMapping("/weekly-focus")
    public List<DailyFocus> getWeeklyFocus() {
        return statsService.getWeeklyFocus();
    }

    @GetMapping("/completed-tasks-by-day")
    public List<DailyCompletedTasks> getCompletedTasks( 
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statsService.getCompletedTasksByDay(from, to);
    }

    @GetMapping("/tag-breakdown")
    public TagBreakdown getTagBreakdown(
        @RequestParam String period){
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Paris"));
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        return switch (period) {
            case "today" -> statsService.getTagBreakdown(today, today);
            case "week" -> statsService.getTagBreakdown(monday, sunday);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
    }

    @GetMapping("/mood-fatigue-trend")
    public MoodFatigueTrendResponse getMoodFatigueTrend(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to){
        return MoodFatigueTrendResponse.from(statsService.getMoodEntries(from, to));
    }
    
}
