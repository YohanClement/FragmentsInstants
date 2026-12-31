package com.fragmentsinstants.application;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.FocusTimeTotal;
import com.fragmentsinstants.domain.SessionSummary;
import com.fragmentsinstants.domain.TagPercentageBreakdown;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@Service
@Transactional(readOnly = true)
public class StatsService {
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private final PomodoroSessionService pomodoroSessionService;
    private final MoodEntryService moodEntryService;
    private final TaskRepository taskRepository;
    private final TagService tagService;

    public StatsService(PomodoroSessionService pomodoroSessionService,
        MoodEntryService moodEntryService,
        TaskRepository taskRepository,
        TagService tagService
    ){
        this.pomodoroSessionService = pomodoroSessionService;
        this.moodEntryService = moodEntryService;
        this.taskRepository = taskRepository;
        this.tagService = tagService;
    }

    public List<DailyFocus> getWeeklyFocus() {
        LocalDate firstDayOfWeek = LocalDate.now(PARIS).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        
        List<DailyFocus> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = firstDayOfWeek.plusDays(i);
            List<PomodoroSessionEntity> pomodoros = pomodoroSessionService.getPomodorosOfDay(day);
            List<SessionSummary> summaries = pomodoros.stream()
                .map(session -> new SessionSummary(session.getCompletionStatus(), 
                    session.getMode(), session.getActualDurationSeconds()))
                .toList();
            
            int focusTimeMinutes = FocusTimeTotal.sum(summaries) / 60;
            
            result.add(new DailyFocus(day, focusTimeMinutes));
        }
        return result;
    }

    public List<MoodEntryEntity> getMoodEntries(LocalDate from, LocalDate to) {
        return moodEntryService.getBetween(from, to);
    }

    public List<DailyCompletedTasks> getCompletedTasksByDay(LocalDate from, LocalDate to) {
        List<DailyCompletedTasks> result = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            // Le jour, transformé en deux moments : son début et le début du lendemain
            Instant start = day.atStartOfDay(PARIS).toInstant();
            Instant end = day.plusDays(1).atStartOfDay(PARIS).toInstant();

            List<TaskEntity> tasks =
                taskRepository.findByCompletedAtGreaterThanEqualAndCompletedAtLessThan(start, end);
            result.add(new DailyCompletedTasks(day, tasks.size()));
        }
        return result; 
    }

    public TagBreakdown getTagBreakdown(LocalDate from, LocalDate to) {
        TagEntity tagAutre = null;
        Map<Long, BigDecimal> secondsByTag = new HashMap<>();
        int periodSeconds = 0;

        for (TagEntity tag : tagService.getTags()) {
            secondsByTag.put(tag.getId(), BigDecimal.ZERO);
            if (tag.getName().equals("Autre")) {
                tagAutre = tag;
            }
        }
        
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            for (PomodoroSessionEntity pomodoro : pomodoroSessionService.getPomodorosOfDay(day)) {
                SessionSummary summary = new SessionSummary(pomodoro.getCompletionStatus(), pomodoro.getMode(), 
                    pomodoro.getActualDurationSeconds());
                int totalSeconds = FocusTimeTotal.sum(List.of(summary));
                periodSeconds += totalSeconds;

                Set<TagEntity> tags;
                if (pomodoro.getTask() == null) {tags = Set.of(tagAutre);
                } else {tags = pomodoro.getTask().getTags();}

                BigDecimal share = new BigDecimal(totalSeconds).divide(new BigDecimal(tags.size()), 10, RoundingMode.HALF_UP);

                for (TagEntity tag : tags) {
                    BigDecimal oldValue = secondsByTag.get(tag.getId());
                    secondsByTag.put(tag.getId(), oldValue.add(share));
                }
            }
        }

        Map<Long, BigDecimal> percentages = TagPercentageBreakdown.apply(secondsByTag);

        List<TagShare> shares = new ArrayList<>();
        for (TagEntity tag : tagService.getTags()) {
            int durationMinutes = secondsByTag.get(tag.getId())
                .divide(new BigDecimal("60"), 0, RoundingMode.HALF_UP)
                .intValue();
            shares.add(new TagShare(tag.getId(), tag.getName(), durationMinutes,
                percentages.get(tag.getId())));
        }
        return new TagBreakdown(periodSeconds / 60, shares);
    }
    
}
