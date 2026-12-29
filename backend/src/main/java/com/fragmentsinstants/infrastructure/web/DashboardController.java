package com.fragmentsinstants.infrastructure.web;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fragmentsinstants.application.DashboardService;
import com.fragmentsinstants.application.DashboardSummary;
import com.fragmentsinstants.application.TaskService;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.web.dto.DashboardDto.DashboardResponse;
import com.fragmentsinstants.infrastructure.web.dto.TaskDto.TaskResponse;

@RestController
@Transactional(readOnly = true)
@RequestMapping ("/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    private final TaskService taskService;

    public DashboardController(DashboardService dashboardService, TaskService taskService){
        this.taskService = taskService;
        this.dashboardService = dashboardService;
    }

    private TaskResponse toResponse(TaskEntity task){
        return TaskResponse.from(task, taskService.getRealMinutes(task), taskService.getRemainingMinutes(task));
    }
    
    @GetMapping ("/today")
    public DashboardResponse getToday(){
        DashboardSummary summary = dashboardService.getToday();
        List<TaskResponse> tasks = summary.todaysTasks().stream()
                .map(this::toResponse)
                .toList();
        return DashboardResponse.from(summary, tasks);
    }
}
