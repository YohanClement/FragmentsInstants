package com.fragmentsinstants;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.fragmentsinstants.domain.CompletionStatus;
import com.fragmentsinstants.domain.Mode;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryEntity;
import com.fragmentsinstants.infrastructure.persistence.MoodEntryRepository;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionEntity;
import com.fragmentsinstants.infrastructure.persistence.PomodoroSessionRepository;
import com.fragmentsinstants.infrastructure.persistence.SettingsEntity;
import com.fragmentsinstants.infrastructure.persistence.SettingsRepository;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

class PersistenceAcrossRestartTest {
    private static final Path DATABASE = Path.of("target/restart-test.db");

    @BeforeEach
    void deleteDatabase() throws IOException {
        Files.deleteIfExists(DATABASE); // on part d'une base vide
    }

    // Démarre l'application sur la base de test
    private ConfigurableApplicationContext startApplication() {
        return new SpringApplicationBuilder(FragmentsInstantsApplication.class).run(
                "--spring.datasource.url=jdbc:sqlite:" + DATABASE + "?foreign_keys=on",
                "--server.port=0");
    }

    @Test
    void dataIsStillThereAfterARestart() {
        // Premier démarrage : on enregistre
        try (ConfigurableApplicationContext context = startApplication()) {
            context.getBean(TagRepository.class).save(new TagEntity("Jardinage"));

            TaskEntity task = context.getBean(TaskRepository.class).save(new TaskEntity("Duolingo"));
            PomodoroSessionEntity pomodoro = new PomodoroSessionEntity(Mode.FOCUS,
                    Instant.parse("2026-12-10T09:00:00Z"), Instant.parse("2026-12-10T09:25:00Z"),
                    CompletionStatus.TERMINEE);
            pomodoro.setTask(task); // relie l'emprunt au livre
            context.getBean(PomodoroSessionRepository.class).save(pomodoro);

            // La ligne des horaires existe déjà : on la lit, on la modifie, on l'enregistre
            SettingsRepository settingsRepository = context.getBean(SettingsRepository.class);
            SettingsEntity settings = settingsRepository.findAll().get(0);
            settings.setFocusDurationMinutes(30);
            settingsRepository.save(settings);

            context.getBean(MoodEntryRepository.class).save((
                new MoodEntryEntity(LocalDate.of(2026, 12, 10), 
                5, 3, 2)));
        } // l'application s'arrête ici

        // Deuxième démarrage : on relit
        try (ConfigurableApplicationContext context = startApplication()) {
            assertThat(context.getBean(TaskRepository.class).findAll())
                    .extracting(TaskEntity::getTitle)
                    .containsExactly("Duolingo");

            List<PomodoroSessionEntity> pomodoros = context.getBean(PomodoroSessionRepository.class).findAll();
            assertThat(pomodoros).hasSize(1);
            assertThat(pomodoros.get(0).getTask()).isNotNull();
            assertThat(pomodoros.get(0).getActualDurationSeconds()).isEqualTo(1500);

            SettingsEntity settings = context.getBean(SettingsRepository.class).findAll().get(0);
            assertThat(settings.getFocusDurationMinutes()).isEqualTo(30);

            TagRepository tags = context.getBean(TagRepository.class);
            assertThat(tags.findByNameIgnoreCase("Jardinage")).isPresent();

            MoodEntryEntity mood = context.getBean(MoodEntryRepository.class).findByDate(LocalDate.of(2026, 12, 10)).orElseThrow();
            assertThat(mood.getMoodScore()).isEqualTo(5);
            assertThat(mood.getPhysicalFatigueScore()).isEqualTo(3);
            assertThat(mood.getMentalFatigueScore()).isEqualTo(2);
        }
    }
}
