package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.domain.TaskStatus;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryRepository;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/stat-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
public class StatsControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private PomodoroSessionRepository pomodoroSessionRepository;
    @Autowired private TagRepository tagRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private MoodEntryRepository moodEntryRepository;
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Test
    void testSessionWithoutTagIsCountedAsAutres() throws Exception{
        Instant noonToday = LocalDate.now(PARIS).atTime(12, 0).atZone(PARIS).toInstant();
        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, noonToday, 
            noonToday.plus(25, ChronoUnit.MINUTES), CompletionStatus.TERMINEE));

        mockMvc.perform(get("/stats/tag-breakdown").param("period", "today"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalMinutes").value(25))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Autre')].durationMinutes").value(25))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Autre')].percentage").value(100.00));
    }

    @Test
    void testPercentageIsSplitBetweenTheTagsOfTheTask() throws Exception {
        Instant noonToday = LocalDate.now(PARIS).atTime(12, 0).atZone(PARIS).toInstant();
        // Préparer
        TagEntity maison = tagRepository.findByNameIgnoreCase("Maison").orElseThrow();
        TagEntity admin = tagRepository.findByNameIgnoreCase("Administratif").orElseThrow();
        TaskEntity task = new TaskEntity("Une tache à deux étiquettes");
        task.setTags(Set.of(maison, admin));
        taskRepository.save(task);

        PomodoroSessionEntity pomodoro1 = new PomodoroSessionEntity(Mode.FOCUS, noonToday, 
            noonToday.plus(30, ChronoUnit.MINUTES), CompletionStatus.TERMINEE);
        pomodoro1.setTask(task);
        pomodoroSessionRepository.save(pomodoro1);

        PomodoroSessionEntity pomodoro2 = new PomodoroSessionEntity(Mode.FOCUS, noonToday, 
            noonToday.plus(10, ChronoUnit.MINUTES), CompletionStatus.TERMINEE);
        pomodoroSessionRepository.save(pomodoro2);

        // Appeler et vérifier
        mockMvc.perform(get("/stats/tag-breakdown").param("period", "today"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalMinutes").value(40))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Maison')].durationMinutes").value(15))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Maison')].percentage").value(37.50))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Administratif')].durationMinutes").value(15))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Administratif')].percentage").value(37.50))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Autre')].durationMinutes").value(10))
            .andExpect(jsonPath("$.tags[?(@.tagName == 'Autre')].percentage").value(25.0));
    }

    @Test
    void everyTagIsAtZeroWithoutPomodoro() throws Exception {
        mockMvc.perform(get("/stats/tag-breakdown").param("period", "today"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalMinutes").value(0))
            .andExpect(jsonPath("$.tags.length()").value(8))
            .andExpect(jsonPath("$.tags[?(@.durationMinutes != 0)]").doesNotExist())
            .andExpect(jsonPath("$.tags[?(@.percentage != 0)]").doesNotExist());
    }

    @Test
    void everyDayIsReturnedEvenWithoutSession() throws Exception {
        // Préparer
        LocalDate firstOfWeek = LocalDate.now(PARIS).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate dayBefore = firstOfWeek.minusDays(1);

        Instant firstOfWeekMorning = firstOfWeek.atTime(8, 0).atZone(PARIS).toInstant();
        Instant dayBeforeMorning = dayBefore.atTime(8, 0).atZone(PARIS).toInstant();

        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, firstOfWeekMorning, 
            firstOfWeekMorning.plus(25, ChronoUnit.MINUTES), CompletionStatus.TERMINEE));

        pomodoroSessionRepository.save(new PomodoroSessionEntity(Mode.FOCUS, dayBeforeMorning, 
            dayBeforeMorning.plus(25, ChronoUnit.MINUTES), CompletionStatus.TERMINEE));

        // Appeler et vérifier
        mockMvc.perform(get("/stats/weekly-focus"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(7))
            .andExpect(jsonPath("$[0].date").value(firstOfWeek.toString()))
            .andExpect(jsonPath("$[0].focusTimeMinutes").value(25))
            .andExpect(jsonPath("$[6].date").value(firstOfWeek.plusDays(6).toString()))
            .andExpect(jsonPath("$[6].focusTimeMinutes").value(0));
    }

    @Test
    void dayWithoutDataIsAbsent() throws Exception {
        // Préparer : rien le 11 mars
        moodEntryRepository.save(new MoodEntryEntity( LocalDate.of(2026, 3, 10), 
            1, 6, 4));
        moodEntryRepository.save(new MoodEntryEntity(LocalDate.of(2026, 3, 12), 
            2, 5, 2));

    mockMvc.perform(get("/stats/mood-fatigue-trend").param("from", "2026-03-10").param("to", "2026-03-16"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.mood.length()").value(2))
        .andExpect(jsonPath("$.mood[0].date").value("2026-03-10"))
        .andExpect(jsonPath("$.mood[0].value").value(1))
        .andExpect(jsonPath("$.mood[1].date").value("2026-03-12"))
        .andExpect(jsonPath("$.mood[1].value").value(2))
        .andExpect(jsonPath("$.physicalFatigue.length()").value(2))
        .andExpect(jsonPath("$.physicalFatigue[0].value").value(6))
        .andExpect(jsonPath("$.physicalFatigue[1].value").value(5))
        .andExpect(jsonPath("$.mentalFatigue.length()").value(2))
        .andExpect(jsonPath("$.mentalFatigue[0].value").value(4))
        .andExpect(jsonPath("$.mentalFatigue[1].value").value(2));
    }

    @Test
    void deliveredParcelsAreCountedByDay() throws Exception {
        Instant day1 = LocalDate.of(2026, 5, 4).atTime(9, 0).atZone(PARIS).toInstant();
        Instant day5 = LocalDate.of(2026, 5, 8).atTime(0, 30).atZone(PARIS).toInstant();


        TaskEntity task1 = new TaskEntity("tache 1");
        task1.setStatus(TaskStatus.TERMINEE);
        task1.setCompletedAt(day1);
        taskRepository.save(task1);

        TaskEntity task2 = new TaskEntity("tache A");
        task2.setStatus(TaskStatus.TERMINEE);
        task2.setCompletedAt(day5);
        taskRepository.save(task2);

        TaskEntity task3 = new TaskEntity("tache Alpha");
        task3.setStatus(TaskStatus.TERMINEE);
        task3.setCompletedAt(day1);
        taskRepository.save(task3);

        mockMvc.perform(get("/stats/completed-tasks-by-day").param("from", "2026-05-04").param("to", "2026-05-10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(7))
        .andExpect(jsonPath("$[0].date").value("2026-05-04"))
        .andExpect(jsonPath("$[0].count").value(2))
        .andExpect(jsonPath("$[4].date").value("2026-05-08"))
        .andExpect(jsonPath("$[4].count").value(1));

    }

}
