package com.fragmentsinstants.infrastructure.web.dto;

import java.time.Instant;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;

import jakarta.validation.constraints.NotNull;

public final class PomodoroSessionDto {
    private PomodoroSessionDto(){}

    public record PomodoroSessionRequest(
        @NotNull Mode mode, 
        @NotNull Instant startedAt, 
        @NotNull Instant endedAt,
        Long taskId,
        @NotNull CompletionStatus completionStatus) 
    {}

    public record PomodoroSessionResponse (
        Long id,
        Mode mode, 
        Instant startedAt, 
        Instant endedAt,
        CompletionStatus completionStatus,
        Integer actualDurationSeconds,
        Long taskId,
        Instant createdAt
    ){
        public static  PomodoroSessionResponse from (PomodoroSessionEntity pomodoro){
            Long taskId = pomodoro.getTask() == null ? null : pomodoro.getTask().getId();
            return new PomodoroSessionResponse(
                pomodoro.getId(),
                pomodoro.getMode(), 
                pomodoro.getStartedAt(), 
                pomodoro.getEndedAt(), 
                pomodoro.getCompletionStatus(),
                pomodoro.getActualDurationSeconds(),
                taskId,
                pomodoro.getCreatedAt()
            );
        }
        
    }

    
}
