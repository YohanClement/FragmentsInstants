package com.fragmentsinstants.application;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.DailyProgress;
import com.fragmentsinstants.domain.DailyWeight;
import com.fragmentsinstants.domain.FocusTimeTotal;
import com.fragmentsinstants.domain.GlobalAverageMood;
import com.fragmentsinstants.domain.MoodSummary;
import com.fragmentsinstants.domain.PomodoroDailyCount;
import com.fragmentsinstants.domain.PomodorosBeforeLongBreak;
import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.domain.RemainingPomodoro;
import com.fragmentsinstants.domain.SessionSummary;
import com.fragmentsinstants.domain.TaskStatus;
import com.fragmentsinstants.domain.TaskWeight;
import com.fragmentsinstants.domain.WeeklyMoodFatigueAverage;
import com.fragmentsinstants.domain.WeeklyProgressAverage;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.SettingsEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;

@Service
@Transactional(readOnly = true)
public class DashboardService {
        private final TaskService taskService;
        private final SettingsService settingsService;
        private final PomodoroSessionService pomodoroSessionService;
        private final MoodEntryService moodEntryService;
        private final StatsService statsService;

        public DashboardService(TaskService taskService, SettingsService settingsService,
                        PomodoroSessionService pomodoroSessionService, MoodEntryService moodEntryService,
                        StatsService statsService) {
                this.taskService = taskService;
                this.settingsService = settingsService;
                this.pomodoroSessionService = pomodoroSessionService;
                this.moodEntryService = moodEntryService;
                this.statsService = statsService;
        }

        public DashboardSummary getToday() {
                SettingsEntity settings = settingsService.get();

                List<TaskEntity> todaysTasks = taskService.getPlannedTodayTasks();

                List<TaskEntity> completedTasks = todaysTasks.stream()
                                .filter(task -> task.getStatus() == TaskStatus.TERMINEE)
                                .toList();

                BigDecimal weightProgress = DailyProgress.percentage(
                                totalWeight(completedTasks, settings),
                                totalWeight(todaysTasks, settings));

                LocalDate today = LocalDate.now(ZoneId.of("Europe/Paris"));
                List<PomodoroSessionEntity> pomodoros = pomodoroSessionService.getPomodorosOfDay(today);

                List<SessionSummary> summaries = pomodoros.stream()
                                .map(pomodoro -> new SessionSummary(pomodoro.getCompletionStatus(),
                                                pomodoro.getMode(), pomodoro.getActualDurationSeconds()))
                                .toList();

                int focusTimeMinutes = FocusTimeTotal.sum(summaries) / 60;
                int pomodoroDailyCount = PomodoroDailyCount.count(summaries);

                RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(pomodoroDailyCount,
                                settings.getPomodorosBeforeLongBreak());

                LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate sunday = monday.plusDays(6);
                List<MoodEntryEntity> moodEntries = moodEntryService.getBetween(monday, sunday);

                List<MoodSummary> moodSummaries = moodEntries.stream()
                                .map(moodEntry -> new MoodSummary(moodEntry.getMoodScore(),
                                                moodEntry.getPhysicalFatigueScore(),
                                                moodEntry.getMentalFatigueScore()))
                                .toList();

                Optional<GlobalAverageMood> weeklyMoodAverage = WeeklyMoodFatigueAverage.of(moodSummaries);

                return new DashboardSummary(
                                todaysTasks,
                                completedTasks.size(),
                                weightProgress,
                                focusTimeMinutes,
                                pomodoroDailyCount,
                                remainingPomodoro,
                                weeklyMoodAverage,
                                getWeeklyActivity(monday, sunday),
                                getWeeklyAverageProgress(monday, today));
        }

        private WeeklyActivity getWeeklyActivity(LocalDate monday, LocalDate sunday) {
                List<SessionSummary> summaries = new ArrayList<>();
                for (LocalDate day = monday; !day.isAfter(sunday); day = day.plusDays(1)) {
                        for (PomodoroSessionEntity pomodoro : pomodoroSessionService.getPomodorosOfDay(day)) {
                                summaries.add(
                                                new SessionSummary(pomodoro.getCompletionStatus(), pomodoro.getMode(),
                                                                pomodoro.getActualDurationSeconds()));
                        }
                }

                int completedTasksCount = statsService.getCompletedTasksByDay(monday, sunday).stream()
                                .mapToInt(DailyCompletedTasks::count)
                                .sum();

                return new WeeklyActivity(
                                PomodoroDailyCount.count(summaries),
                                FocusTimeTotal.sum(summaries) / 60,
                                completedTasksCount);
        }

        public DailyWeight getDailyWeight(LocalDate day) {
                SettingsEntity settings = settingsService.get();
                List<TaskEntity> planned = taskService.getPlannedTasks(day);

                List<TaskEntity> finished = planned.stream()
                                .filter(task -> day.equals(TaskService.toDay(task.getCompletedAt())))
                                .toList();

                return new DailyWeight(totalWeight(finished, settings), totalWeight(planned, settings));
        }

        private Optional<BigDecimal> getWeeklyAverageProgress(LocalDate monday, LocalDate today) {
                List<DailyWeight> days = new ArrayList<>();
                for (LocalDate day = monday; !day.isAfter(today); day = day.plusDays(1)) {
                        days.add(getDailyWeight(day));
                }
                return WeeklyProgressAverage.of(days);
        }

        private BigDecimal coefficientFor(Priority taskPriority, SettingsEntity settings) {
                return switch (taskPriority) {
                        case BASSE -> settings.getPriorityCoefficientLow();
                        case NORMALE -> settings.getPriorityCoefficientNormal();
                        case HAUTE -> settings.getPriorityCoefficientHigh();
                        case CRITIQUE -> settings.getPriorityCoefficientCritical();
                };
        }

        private BigDecimal totalWeight(List<TaskEntity> tasks, SettingsEntity settings) {
                BigDecimal total = BigDecimal.ZERO;
                for (TaskEntity task : tasks) {
                        BigDecimal coefficient = coefficientFor(task.getPriority(), settings);
                        BigDecimal weight = TaskWeight.weight(task.getEstimatedMinutes(), coefficient);
                        total = total.add(weight);
                }
                return total;
        }

}
