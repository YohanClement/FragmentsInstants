package com.fragmentsinstants.application;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@Service
@Transactional
public class PomodoroSessionService {
    private final PomodoroSessionRepository pomodoroRepository;
    private final TaskRepository taskRepository;

    public PomodoroSessionService(PomodoroSessionRepository pomodoroSessionRepository, TaskRepository taskRepository){
        this.pomodoroRepository = pomodoroSessionRepository;
        this.taskRepository = taskRepository;
    }   

    public PomodoroSessionEntity createPomodoro(Mode mode, Instant start, Instant end, CompletionStatus status, Long taskId){
        if(end.isBefore(start)){
            throw new BusinessRuleException("Cette session semble se terminer avant d'avoir commencé, elle n'a pas été enregistrée.");
        }
        TaskEntity task = null;
        if(taskId != null) task = taskRepository.findById(taskId).orElseThrow();

        PomodoroSessionEntity pomodoro = new PomodoroSessionEntity(mode, start, end, status);
        pomodoro.setTask(task);

        return pomodoroRepository.save(pomodoro);
    }

    public List<PomodoroSessionEntity> getPomodorosOfDay(LocalDate date){
        ZoneId paris = ZoneId.of("Europe/Paris");
        Instant start =  date.atStartOfDay(paris).toInstant();
        Instant end = date.plusDays(1).atStartOfDay(paris).toInstant();
        return pomodoroRepository.findByStartedAtGreaterThanEqualAndStartedAtLessThan(start, end);
    }
    
}
