package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

public class PomodorosBeforeLongBreakTest {
    
    // Début de journée, aucun focus terminé : toute la série est devant soi (4 restants)
    // et la prochaine pause est courte. Piège : 0 % 4 vaut 0 comme 8 % 4,
    // c'est la condition count > 0 qui évite d'annoncer une pause longue dès le matin.
    @Test
    void testNoPomodorosDone(){
        int count = 0;
        int threshold = 4;

        RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(count, threshold);

        assertThat(remainingPomodoro.remaining()).isEqualTo(4);
        assertThat(remainingPomodoro.nextBreakType()).isEqualTo(NextBreakType.COURTE);
    }

    // En cours de série : 6 focus faits, on est au 2e de la 2e série,
    // il en reste 2 avant la pause longue, la prochaine pause est courte.
    @Test
    void testCountIsNotMultipleOfThreshold(){
        int count = 6;
        int threshold = 4;

        RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(count, threshold);

        assertThat(remainingPomodoro.remaining()).isEqualTo(2);
        assertThat(remainingPomodoro.nextBreakType()).isEqualTo(NextBreakType.COURTE);
    }

    // Fin de série : 8 focus faits, la 2e série est bouclée,
    // la pause longue est due maintenant (0 restant).
    @Test
    void testCountIsMultipleOfThreshold(){
        int count = 8;
        int threshold = 4;

        RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(count, threshold);

        assertThat(remainingPomodoro.remaining()).isEqualTo(0);
        assertThat(remainingPomodoro.nextBreakType()).isEqualTo(NextBreakType.LONGUE);
    }

    // Seuil à 1 (pause longue après chaque focus), aucun focus fait :
    // même avec ce seuil, pas de pause longue avant d'avoir travaillé.
    @Test
    void testThresholdIsOneAndNoPomodoroDone(){
        int count = 0;
        int threshold = 1;

        RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(count, threshold);

        assertThat(remainingPomodoro.remaining()).isEqualTo(1);
        assertThat(remainingPomodoro.nextBreakType()).isEqualTo(NextBreakType.COURTE);
    }

    // Seuil à 1, 3 focus faits : chaque focus boucle une série,
    // donc la pause longue est toujours due (0 restant).
    @Test
    void testThresholdIsOneAndPomodorosDone(){
        int count = 3;
        int threshold = 1;

        RemainingPomodoro remainingPomodoro = PomodorosBeforeLongBreak.remaining(count, threshold);

        assertThat(remainingPomodoro.remaining()).isEqualTo(0);
        assertThat(remainingPomodoro.nextBreakType()).isEqualTo(NextBreakType.LONGUE);
    }
}
