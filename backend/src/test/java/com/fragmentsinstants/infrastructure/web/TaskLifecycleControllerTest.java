package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/task-lifecycle-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
class TaskLifecycleControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PomodoroSessionRepository pomodoroSessionRepository;

    Long taskId;

    TaskEntity taskEntity;

    Long pomodoroId;

    PomodoroSessionEntity pomodoroSessionEntity;
    
    Instant now = Instant.now();
    LocalDate dateofNow = LocalDate.ofInstant(now, ZoneId.of("Europe/Paris"));

    @BeforeEach 
    void createTaskEntity(){
        taskEntity = new TaskEntity("Mytask");
        taskEntity.setDueDate(LocalDate.now());
        taskEntity.setPriority(Priority.HAUTE);
        taskRepository.save(taskEntity);
        taskId = taskEntity.getId();

        pomodoroSessionEntity = new PomodoroSessionEntity(Mode.FOCUS, now, now.plusSeconds(3600), 
        3600, CompletionStatus.TERMINEE);
        pomodoroSessionEntity.setTask(taskEntity);
        pomodoroSessionRepository.save(pomodoroSessionEntity);
        pomodoroId = pomodoroSessionEntity.getId();
        
    }

    @Test
    void testPostCompletetask() throws Exception {
        mockMvc.perform(get("/tasks").param("filter", "today"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.title == 'Mytask')]").exists());
        
        mockMvc.perform(post("/tasks/" + taskId + "/complete"))
        .andExpect(status().isOk());

        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Mytask"))
        .andExpect(jsonPath("$.status").value("TERMINEE"))
        .andExpect(jsonPath("$.completedAt").isNotEmpty());

        mockMvc.perform(get("/tasks").param("filter", "all"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.title == 'Mytask')]").doesNotExist());

        mockMvc.perform(get("/tasks").param("filter", "important"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.title == 'Mytask')]").doesNotExist());

        mockMvc.perform(get("/tasks").param("filter", "today"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.title == 'Mytask')]").doesNotExist());
    }

    @Test
    void testPostReOpen() throws Exception {
        mockMvc.perform(post("/tasks/" + taskId + "/complete"))
        .andExpect(status().isOk());

        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("TERMINEE"))
        .andExpect(jsonPath("$.completedAt").isNotEmpty())
        .andExpect(jsonPath("$.realMinutes").value(60));

        mockMvc.perform(post("/tasks/" + taskId + "/reopen"))
        .andExpect(status().isOk());
        
        mockMvc.perform(get("/tasks/"+ taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completedAt").isEmpty())
        .andExpect(jsonPath("$.status").value("ACTIVE"))
        .andExpect(jsonPath("$.realMinutes").value(60));   
    }

    @Test
    void testPostPause() throws Exception {
        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completedAt").isEmpty())
        .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/tasks/" + taskId + "/pause"))
        .andExpect(status().isOk());
        
        mockMvc.perform(get("/tasks/"+ taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completedAt").isEmpty())
        .andExpect(jsonPath("$.status").value("EN_PAUSE")); 
    }

    @Test
    void testPostResume() throws Exception {
        mockMvc.perform(post("/tasks/" + taskId + "/pause"))
        .andExpect(status().isOk());
        
        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completedAt").isEmpty())
        .andExpect(jsonPath("$.status").value("EN_PAUSE"));

        mockMvc.perform(post("/tasks/" + taskId + "/resume"))
        .andExpect(status().isOk());
        
        mockMvc.perform(get("/tasks/"+ taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completedAt").isEmpty())
        .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void testDelete() throws Exception {

        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(get("/pomodoro-sessions")
        .param("date", dateofNow.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == "+ pomodoroId + ")]").exists());

        mockMvc.perform(delete("/tasks/" + taskId))
        .andExpect(status().isOk());
        
        mockMvc.perform(get("/tasks/"+ taskId))
        .andExpect(status().isNotFound());

        mockMvc.perform(get("/pomodoro-sessions")
        .param("date", dateofNow.toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath(
            "$[?(@.id == " + pomodoroId +
            "&&  @.taskId == null " +
            "&&  @.actualDurationSeconds == 3600 )]")
        .exists());
    }
    
}
