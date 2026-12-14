package com.fragmentsinstants.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/pomodoro-session-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
class PomodoroSessionControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PomodoroSessionRepository pomodoroRepository;

    Long taskId;

    @BeforeEach
    void createTaskEntity(){
        TaskEntity taskEntity = new TaskEntity("TaskB");
        taskEntity.setEstimatedMinutes(30);
        taskEntity.setPriority(Priority.CRITIQUE);
        taskRepository.save(taskEntity);
        taskId = taskEntity.getId();
    }

    //Enregistrement d'un session pomodoro
    @Test
    void testPostCreateSession() throws Exception {
        mockMvc.perform(post("/pomodoro-sessions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "mode": "FOCUS",
                "startedAt": "2026-12-14T09:00:00Z",
                "endedAt":   "2026-12-14T09:10:00Z",
                "completionStatus": "TERMINEE"
            }
        """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.actualDurationSeconds").value(600))
        .andExpect(jsonPath("$.taskId").doesNotExist());
    }

    //le serveur ignore la durée envoyée par le front
    @Test
    void testPostWrongDuration() throws Exception {
        mockMvc.perform(post("/pomodoro-sessions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "mode": "FOCUS",
                "startedAt": "2026-12-14T09:00:00Z",
                "endedAt":   "2026-12-14T09:10:00Z",
                "completionStatus": "TERMINEE",
                "actualDurationSeconds": 42
            }
        """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.actualDurationSeconds").value(600));
    }

    //Task est optional
    @Test
    void testPostWithTaskId() throws Exception {
        mockMvc.perform(post("/pomodoro-sessions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "mode": "FOCUS",
                "startedAt": "2026-12-14T09:00:00Z",
                "endedAt":   "2026-12-14T09:10:00Z",
                "completionStatus": "TERMINEE",
                "taskId": %d
            }
        """.formatted(taskId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.actualDurationSeconds").value(600))
        .andExpect(jsonPath("$.taskId").value(taskId));
    }
     
    //Requette ou completionStatus est manquant 
    @Test
    void testPostCompletionStatusMissing() throws Exception {
        mockMvc.perform(post("/pomodoro-sessions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "mode": "FOCUS",
                "startedAt": "2026-12-14T09:00:00Z",
                "endedAt":   "2026-12-14T09:10:00Z"
            }
        """))
        .andExpect(status().isBadRequest());

        assertThat(pomodoroRepository.count()).isZero();
    }
    
    
}
