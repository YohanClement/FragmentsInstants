package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class PomodoroDailyCountTest {

    //On teste le cas nominal : 2 focus terminées compter   
    @Test
    void testDailyCount(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500)
        );

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isEqualTo(2);
    }

    //Une session FOCUS interrompue n'est pas pris en compte
    @Test
    void testFocusInterrompuDoesNotCount(){
         List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.INTERROMPUE, Mode.FOCUS, 1500)
        );

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isEqualTo(1);
    }

    //Une pause courte ne compte pas
    @Test
    void testPauseCourteDoesNotCount(){
         List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_COURTE, 1500)
        );

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isEqualTo(1);
    }

    //Une pause longue ne compte pas
    @Test
    void testPauseLongueDoesNotCount(){
         List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_LONGUE, 1500)
        );

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isEqualTo(1);
    }

    
    //Deux pauses ne comptent pas
    @Test
    void testDeuxPausesDoNotCount(){
         List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_COURTE, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_LONGUE, 1500)
        );

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isZero();
    }

    //Une liste vide donne 0
    @Test
    void testEmptyList(){
        List<SessionSummary> listPomodoro = List.of();

        int dailyCount = PomodoroDailyCount.count(listPomodoro);

        assertThat(dailyCount).isZero();
    }
    
}
