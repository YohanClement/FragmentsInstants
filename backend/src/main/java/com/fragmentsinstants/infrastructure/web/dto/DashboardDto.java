package com.fragmentsinstants.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.fragmentsinstants.application.DashboardSummary;
import com.fragmentsinstants.application.WeeklyActivity;
import com.fragmentsinstants.domain.GlobalAverageMood;
import com.fragmentsinstants.domain.NextBreakType;
import com.fragmentsinstants.infrastructure.web.dto.TaskDto.TaskResponse;

public class DashboardDto {
    private DashboardDto() {
    }

    public record WeeklyMoodFatigueAveragesResponse(Double mood,
            Double physicalFatigue, Double mentalFatigue) {
        public static WeeklyMoodFatigueAveragesResponse from(Optional<GlobalAverageMood> average) {
            return average
                    .map(a -> new WeeklyMoodFatigueAveragesResponse(
                            a.moodAverage(), a.physicalAverage(), a.mentalAverage()))
                    .orElse(new WeeklyMoodFatigueAveragesResponse(
                            null, null, null));
        }
    }

    public record DashboardResponse(
            List<TaskResponse> todaysTasks,
            int completedTaskTodayCount,
            int cumulativeFocusTimeMinutes,
            BigDecimal weightedProgress,
            int pomodoroDailyCount,
            int pomodorosRemainingBeforeLongBreak,
            NextBreakType nextBreakType,
            WeeklyMoodFatigueAveragesResponse weeklyMoodFatigueAverages,
            WeeklyActivity weeklyActivity,
            BigDecimal weeklyAverageProgress
        ) {
        public static DashboardResponse from(DashboardSummary summary, List<TaskResponse> todaysTasks) {
            return new DashboardResponse(
                    todaysTasks,
                    summary.completedTasksTodayCount(),
                    summary.focusTimeMinutes(),
                    summary.weightedProgress(),
                    summary.pomodoroDailyCount(),
                    summary.remainingPomodoro().remaining(),
                    summary.remainingPomodoro().nextBreakType(),
                    WeeklyMoodFatigueAveragesResponse.from(summary.weeklyMoodAverage()),
                    summary.weeklyActivity(),
                    summary.weeklyAverageProgress(). orElse(null)
                );
        }
    }

}
