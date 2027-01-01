package com.fragmentsinstants.application;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.fragmentsinstants.domain.PlannedTask;
import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.domain.RemainingTime;
import com.fragmentsinstants.domain.TaskStatus;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final PomodoroSessionRepository pomodoroRepository;

    public TaskService(TaskRepository taskRepository, TagRepository tagRepository,
            PomodoroSessionRepository pomodoroSessionRepository) {
        this.taskRepository = taskRepository;
        this.tagRepository = tagRepository;
        this.pomodoroRepository = pomodoroSessionRepository;
    }

    public TaskEntity createTask(String title, Priority priority, String description, Integer estimatedMinutes,
            LocalDate dueDate, Set<Long> tagIds) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("Il manque juste un titre à cette tâche.");
        }
        TaskEntity task = new TaskEntity(title);
        if (priority != null)
            task.setPriority(priority);
        task.setDescription(description);
        task.setEstimatedMinutes(estimatedMinutes);
        task.setDueDate(dueDate);
        task.setTags(resolveTags(tagIds));
        return taskRepository.save(task);
    }

    public TaskEntity updateTask(Long id, String title, Priority priority, String description, Integer estimatedMinutes,
            LocalDate dueDate, Set<Long> tagIds) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("Il manque juste un titre à cette tâche.");
        }
        task.setTitle(title);
        if (priority != null)
            task.setPriority(priority);
        task.setDescription(description);
        task.setEstimatedMinutes(estimatedMinutes);
        task.setDueDate(dueDate);
        task.setTags(resolveTags(tagIds));
        return task;
    }

    public void deleteTask(Long id) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        List<PomodoroSessionEntity> pomodoros = pomodoroRepository.findByTask(task);
        for (PomodoroSessionEntity pomodoroSession : pomodoros) {
            pomodoroSession.setTask(null);
        }
        taskRepository.delete(task);
    }

    public TaskEntity completeTask(Long id) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        if (task.getStatus() == TaskStatus.TERMINEE) {
            return task;
        } else {
            task.setCompletedAt(Instant.now());
            task.setStatus(TaskStatus.TERMINEE);
            return task;
        }
    }

    public TaskEntity reopenTask(Long id) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        TaskStatus status = task.getStatus();
        if (status == TaskStatus.TERMINEE) {
            task.setStatus(TaskStatus.ACTIVE);
            task.setCompletedAt(null);
        }
        return task;
    }

    public TaskEntity pauseTask(Long id) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        TaskStatus status = task.getStatus();
        if (status != TaskStatus.TERMINEE) {
            task.setStatus(TaskStatus.EN_PAUSE);
        } else {
            throw new BusinessRuleException("Cette tâche est déjà terminée, tu peux la rouvrir si besoin.");
        }
        return task;
    }

    public TaskEntity resumeTask(Long id) {
        TaskEntity task = taskRepository.findById(id).orElseThrow();
        TaskStatus status = task.getStatus();
        if (status != TaskStatus.TERMINEE) {
            task.setStatus(TaskStatus.ACTIVE);
        } else {
            throw new BusinessRuleException("Cette tâche est déjà terminée, tu peux la rouvrir si besoin.");
        }
        return task;
    }

    private Set<TagEntity> resolveTags(Set<Long> tagIds) {
        Set<TagEntity> tags = new HashSet<>();
        if (tagIds != null) {
            tags.addAll(tagRepository.findAllById(tagIds));
        }
        if (tags.isEmpty()) {
            tags.add(tagRepository.findByNameIgnoreCase("Autre").orElseThrow());
        } else if (tags.size() > 1) {
            tags.removeIf(tag -> tag.getName().equals("Autre"));
        }
        return tags;
    }

    public List<TaskEntity> getCompletedTasks() {
        return taskRepository.findByStatus(TaskStatus.TERMINEE);
    }

    public List<TaskEntity> getAllTasksNotCompleted() {
        return taskRepository.findByStatusNot(TaskStatus.TERMINEE);
    }

    public List<TaskEntity> getTodaysTasks() {
        return taskRepository.findByDueDateLessThanEqualAndStatusNot(LocalDate.now(ZoneId.of("Europe/Paris")),
                TaskStatus.TERMINEE);
    }

    public List<TaskEntity> getImportantTasks() {
        List<Priority> priorities = List.of(Priority.CRITIQUE, Priority.HAUTE);
        return taskRepository.findByPriorityInAndStatusNot(priorities, TaskStatus.TERMINEE);
    }

    public TaskEntity getTask(Long id) {
        return taskRepository.findById(id).orElseThrow();
    }

    public Integer getRealMinutes(TaskEntity task) {
        Integer realTime = 0;
        for (PomodoroSessionEntity pomodoro : pomodoroRepository.findByTask(task)) {
            realTime += pomodoro.getActualDurationSeconds();
        }
        ;
        realTime = realTime / 60;
        return realTime;
    }

    public Integer getRemainingMinutes(TaskEntity task) {
        return RemainingTime.computeRemaining(task.getEstimatedMinutes(), getRealMinutes(task));
    }

    static LocalDate toDay(Instant instant) {
        return instant == null ? null : LocalDate.ofInstant(instant, ZoneId.of("Europe/Paris"));
    }

    public List<TaskEntity> getPlannedTasks(LocalDate day) {
        return taskRepository.findAll().stream()
                .filter(task -> PlannedTask.isPlannedOn(
                        day,
                        toDay(task.getCreatedAt()),
                        task.getDueDate(),
                        toDay(task.getCompletedAt())))
                .toList();
    }

    public List<TaskEntity> getPlannedTodayTasks() {
        return getPlannedTasks(LocalDate.now(ZoneId.of("Europe/Paris")));
    }

}
