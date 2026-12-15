package com.fragmentsinstants.infrastructure.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fragmentsinstants.application.PomodoroSessionService;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.web.dto.PomodoroSessionDto.PomodoroSessionRequest;
import com.fragmentsinstants.infrastructure.web.dto.PomodoroSessionDto.PomodoroSessionResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping ("/pomodoro-sessions")
public class PomodoroSessionController {
    private final PomodoroSessionService pomodoroService;

    public PomodoroSessionController(PomodoroSessionService pomodoroSessionService){
        this.pomodoroService = pomodoroSessionService;
    }

    private PomodoroSessionResponse toResponse(PomodoroSessionEntity pomodoro){
        return PomodoroSessionResponse.from(pomodoro);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PomodoroSessionResponse createPomodoroSession(
        @Valid @RequestBody PomodoroSessionRequest pomodoroRequest){
            PomodoroSessionEntity pomodoro = pomodoroService.createPomodoro(
                pomodoroRequest.mode(), 
                pomodoroRequest.startedAt(), 
                pomodoroRequest.endedAt(), 
                pomodoroRequest.completionStatus(),
                pomodoroRequest.taskId());
            return toResponse(pomodoro);
    }

    @GetMapping
    public List<PomodoroSessionResponse> getPomodoroSession(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        List<PomodoroSessionEntity> pomodoros = pomodoroService.getPomodorosOfDay(date);
        return  pomodoros.stream().map(this::toResponse).toList();
    }

    
}
