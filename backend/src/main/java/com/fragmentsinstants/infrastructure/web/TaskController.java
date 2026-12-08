package com.fragmentsinstants.infrastructure.web;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.fragmentsinstants.application.TaskService;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.web.dto.TaskDtos.TaskRequest;
import com.fragmentsinstants.infrastructure.web.dto.TaskDtos.TaskResponse;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

@RestController
@Transactional 
@RequestMapping ("/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService){
        this.taskService = taskService;
    }

    private TaskResponse toResponse(TaskEntity task){
        return TaskResponse.from(task, taskService.getRealMinutes(task), taskService.getRemainingMinutes(task));
    }

    @GetMapping ("/{id}")
    public TaskResponse getTask(@PathVariable Long id){
        return toResponse(taskService.getTask(id));
    }

    @GetMapping ("")
    public List<TaskResponse> getTasksFilter(@RequestParam(defaultValue = "all") String filter){
        List<TaskEntity> tasks = switch (filter) {
            case "all" -> taskService.getAllTasksNotCompleted();
            case "today" -> taskService.getTodaysTasks();
            case "important" -> taskService.getImportantTasks();
            case "completed" -> taskService.getCompletedTasks();
            default  ->  throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
        return tasks.stream().map(this::toResponse).toList();
    }

    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid @RequestBody TaskRequest taskRequest){
        TaskEntity task = taskService.createTask(taskRequest.title(), taskRequest.priority(), taskRequest.description(), 
        taskRequest.estimatedMinutes(), taskRequest.dueDate(), taskRequest.tagIds());
        return toResponse(task);
    }

    @PutMapping ("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest taskRequest){
        return toResponse(taskService.updateTask(id, taskRequest.title(), taskRequest.priority(), taskRequest.description(), taskRequest.estimatedMinutes(), taskRequest.dueDate(), taskRequest.tagIds()));
    }

    @DeleteMapping ("/{id}")
    public void deleteTask(@PathVariable Long id){
        taskService.deleteTask(id);
    }

    @PostMapping ("/{id}/complete")
    public TaskResponse completeTask(@PathVariable Long id){
        return toResponse(taskService.completeTask(id));
    }

    @PostMapping ("/{id}/reopen")
    public TaskResponse reopenTask(@PathVariable Long id){
        return toResponse(taskService.reopenTask(id));
    }

    @PostMapping ("/{id}/pause")
    public TaskResponse pauseTask(@PathVariable Long id){
        return toResponse(taskService.pauseTask(id));
    }

    @PostMapping ("/{id}/resume")
    public TaskResponse resumeTask(@PathVariable Long id){
        return toResponse(taskService.resumeTask(id));
    }
}
