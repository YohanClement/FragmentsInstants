package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class FocusTimeTotalTest {

    //On test le cas nominal : 2 sessions Focus additionnées
    @Test
    void testSumOfFocus(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500)
        );

        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isEqualTo(3000);
    }

     //On teste que seul les sessions en mode focus soient comptées dans le total (les pauses courtes sont ignorées)
    @Test
    void testSumOfFocusAndPauseCourte(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_COURTE, 1500)
        );

        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isEqualTo(1500);
    }

    //On teste que seul les sessions en mode focus soient comptées dans le total (les pauses longues sont ignorées)
    @Test
    void testSumOfFocusAndPauseLongue(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_LONGUE, 1500)
        );

        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isEqualTo(1500);
    }

    //On ignore le CompletionStatus dans le calcul
    @Test
    void testSumIgnoreCompletionStatus(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 1500),
            new SessionSummary(CompletionStatus.INTERROMPUE, Mode.FOCUS, 1500)
        );
        
        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isEqualTo(3000);
    }

    //les sessions inférieures à 60s ne sont pas comptées
    @Test
    void testSessionUnder60sIgnored(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 59),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.FOCUS, 60)
        );

        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isEqualTo(60);
    }
    
    //Une liste vide donne 0s
    @Test
    void testEmptyList(){
        List<SessionSummary> listPomodoro = List.of();

        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isZero();
    }

    //On teste que 2 pauses ne soit pas comptées.
    @Test
    void testSumPauseCourteAndPauseLongue(){
        List<SessionSummary> listPomodoro = List.of(
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_COURTE, 1500),
            new SessionSummary(CompletionStatus.TERMINEE, Mode.PAUSE_LONGUE, 1500)
        );
        
        int total = FocusTimeTotal.sum(listPomodoro);

        assertThat(total).isZero();
    }
}
