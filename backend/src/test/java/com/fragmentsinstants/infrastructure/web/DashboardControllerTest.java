package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.hamcrest.Matchers.nullValue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.domain.Priority;
import com.fragmentsinstants.domain.TaskStatus;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryRepository;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/Dashboard-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
public class DashboardControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private PomodoroSessionRepository pomodoroSessionRepository;
    @Autowired
    private MoodEntryRepository moodEntryRepository;

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Test
    void testEmptyDayNoTask() throws Exception {
        mockMvc.perform(get("/dashboard/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todaysTasks").isEmpty())
                .andExpect(jsonPath("$.completedTaskTodayCount").value(0))
                .andExpect(jsonPath("$.cumulativeFocusTimeMinutes").value(0))
                .andExpect(jsonPath("$.weightedProgress").value(0))
                .andExpect(jsonPath("$.pomodoroDailyCount").value(0))
                .andExpect(jsonPath("$.pomodorosRemainingBeforeLongBreak").value(4))
                .andExpect(jsonPath("$.nextBreakType").value("COURTE"))
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.mood").value(nullValue()))
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.physicalFatigue").value(nullValue()))
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.mentalFatigue").value(nullValue()))
                .andExpect(jsonPath("$.weeklyAverageProgress").value(nullValue()));
    }

    @Test
    void testReturnedTaskToday() throws Exception {
        TaskEntity DueYesterday = new TaskEntity("DueYesterday");
        DueYesterday.setDueDate(LocalDate.now().minusDays(1));
        DueYesterday.setStatus(TaskStatus.ACTIVE);
        DueYesterday.setEstimatedMinutes(60);
        DueYesterday.setPriority(Priority.HAUTE);

        TaskEntity DoneNow = new TaskEntity("DoneNow");
        DoneNow.setStatus(TaskStatus.TERMINEE);
        DoneNow.setEstimatedMinutes(30);
        DoneNow.setPriority(Priority.BASSE);
        DoneNow.setCompletedAt(Instant.now());

        TaskEntity notPlanned = new TaskEntity("ToDO");
        notPlanned.setStatus(TaskStatus.ACTIVE);
        notPlanned.setEstimatedMinutes(60);
        notPlanned.setPriority(Priority.CRITIQUE);

        taskRepository.save(DueYesterday);
        taskRepository.save(DoneNow);
        taskRepository.save(notPlanned);

        mockMvc.perform(get("/dashboard/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todaysTasks[?(@.title == 'DueYesterday')]").exists())
                .andExpect(jsonPath("$.todaysTasks[?(@.title == 'DoneNow')]").exists())
                .andExpect(jsonPath("$.todaysTasks[?(@.title == 'ToDO')]").doesNotExist())
                .andExpect(jsonPath("$.completedTaskTodayCount").value(1))
                .andExpect(jsonPath("$.weightedProgress").value(25.0))
                .andExpect(jsonPath("$.weeklyAverageProgress").value(25.0));
    }

    @Test
    void onlyTodaysPomodorosAreCounted() throws Exception {
        // Préparer
        Instant noonToday = LocalDate.now(PARIS).atTime(12, 0).atZone(PARIS).toInstant();
        Instant noonYesterday = LocalDate.now(PARIS).minusDays(1).atTime(12, 0).atZone(PARIS).toInstant();

        pomodoroSessionRepository.save(
                new PomodoroSessionEntity(Mode.FOCUS, noonToday, noonToday.plus(25, ChronoUnit.MINUTES),
                        CompletionStatus.TERMINEE));
        pomodoroSessionRepository.save(
                new PomodoroSessionEntity(Mode.FOCUS, noonToday, noonToday.plus(10, ChronoUnit.MINUTES),
                        CompletionStatus.INTERROMPUE));
        pomodoroSessionRepository.save(
                new PomodoroSessionEntity(Mode.PAUSE_COURTE, noonToday, noonToday.plus(5, ChronoUnit.MINUTES),
                        CompletionStatus.TERMINEE));
        pomodoroSessionRepository.save(
                new PomodoroSessionEntity(Mode.FOCUS, noonYesterday, noonYesterday.plus(25, ChronoUnit.MINUTES),
                        CompletionStatus.TERMINEE));

        // Appeler et vérifier
        mockMvc.perform(get("/dashboard/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cumulativeFocusTimeMinutes").value(35))
                .andExpect(jsonPath("$.pomodoroDailyCount").value(1))
                .andExpect(jsonPath("$.pomodorosRemainingBeforeLongBreak").value(3))
                .andExpect(jsonPath("$.nextBreakType").value("COURTE"));
    }

    @Test
    void onlyThisWeeksRatingsAreAveraged() throws Exception {
        // Préparer
        LocalDate today = LocalDate.now(PARIS);
        moodEntryRepository.save(new MoodEntryEntity(today, 5,
                3, 2));
        moodEntryRepository.save(new MoodEntryEntity(today.minusDays(7), 1,
                7, 7));

        // Appeler et vérifier
        mockMvc.perform(get("/dashboard/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.mood").value(5.0))
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.physicalFatigue").value(3.0))
                .andExpect(jsonPath("$.weeklyMoodFatigueAverages.mentalFatigue").value(2.0));
    }

    @Test
    void onlyThisWeeksActivityIsCounted() throws Exception {
        // Préparer
        LocalDate monday = LocalDate.now(PARIS).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Instant mondayNoon = monday.atTime(12, 0).atZone(PARIS).toInstant();
        Instant lastSundayNoon = monday.minusDays(1).atTime(12, 0).atZone(PARIS).toInstant();

        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, mondayNoon, mondayNoon.plus(30, ChronoUnit.MINUTES), CompletionStatus.TERMINEE));
        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, mondayNoon, mondayNoon.plus(10, ChronoUnit.MINUTES), CompletionStatus.INTERROMPUE));
        
        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, lastSundayNoon, lastSundayNoon.plus(30, ChronoUnit.MINUTES), CompletionStatus.TERMINEE));

        TaskEntity task = new TaskEntity("Lundi");
        task.setCompletedAt(mondayNoon);
        task.setStatus(TaskStatus.TERMINEE);
        taskRepository.save(task);

        TaskEntity oldTask = new TaskEntity("Dimanche dernier");
        oldTask.setCompletedAt(lastSundayNoon);
        oldTask.setStatus(TaskStatus.TERMINEE);
        taskRepository.save(oldTask);

        // Appeler et vérifier
        mockMvc.perform(get("/dashboard/today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weeklyActivity.pomodoroCount").value(1))
                .andExpect(jsonPath("$.weeklyActivity.focusTimeMinutes").value(40))
                .andExpect(jsonPath("$.weeklyActivity.completedTasksCount").value(1));
    }
}
