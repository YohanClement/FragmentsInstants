package com.fragmentsinstants.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.fragmentsinstants.domain.GlobalAverageMood;
import com.fragmentsinstants.domain.RemainingPomodoro;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;

public record DashboardSummary(
    List<TaskEntity> todaysTasks,
    int completedTasksTodayCount,
    BigDecimal weightedProgress,
    int focusTimeMinutes,
    int pomodoroDailyCount,
    RemainingPomodoro remainingPomodoro,
    Optional<GlobalAverageMood> weeklyMoodAverage,
    WeeklyActivity weeklyActivity,
    Optional<BigDecimal> weeklyAverageProgress
) {}
