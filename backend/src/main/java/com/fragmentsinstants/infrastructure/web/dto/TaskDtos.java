package com.fragmentsinstants.infrastructure.web.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.domain.TaskStatus;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;

public final class TaskDtos {
    private TaskDtos(){}

    public record TaskRequest( 
        @NotBlank @Size(max= 100) String title,
        @Size(max= 1000) String description,
        @PositiveOrZero Integer estimatedMinutes,
        Priority priority,
        LocalDate dueDate,
        Set<Long> tagIds
    ){}

    public record TagResponse(Long id, String name, boolean isDefault, boolean isProtected) {
        public static TagResponse from(TagEntity tag) {
            return new TagResponse(
                tag.getId(), 
                tag.getName(), 
                tag.isDefault(), 
                tag.isProtected()
            );
        }
    }

    public record TaskResponse(Long id, String title, String description, Set<TagResponse> tags, Priority priority, TaskStatus status, 
        LocalDate dueDate, Instant completedAt, Instant createdAt, Instant updatedAt, Integer estimatedMinutes, Integer realMinutes, Integer remainingMinutes) {
        public static TaskResponse from(TaskEntity task, Integer realMinutes, Integer remainingMinutes){
            return new TaskResponse(
                task.getId(), 
                task.getTitle(),
                task.getDescription(),
                task.getTags().stream().map(TagResponse::from).collect(Collectors.toSet()),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                task.getCompletedAt(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getEstimatedMinutes(),
                realMinutes,
                remainingMinutes
            );
        }
    }


}