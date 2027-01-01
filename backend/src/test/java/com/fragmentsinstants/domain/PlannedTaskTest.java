package com.fragmentsinstants.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlannedTaskTest {
        private static final LocalDate TUESDAY = LocalDate.of(2027, 1, 5);

        @ParameterizedTest
        @CsvSource({
                        // emprunté, à rendre, rendu, attendu mardi ?
                        "2027-01-04, 2027-01-05,            , true", // à rendre mardi
                        "2027-01-04, 2027-01-04,            , true", // en retard
                        "2027-01-04, 2027-01-06,            , false", // à rendre plus tard
                        "2027-01-04,           ,            , false", // sans date de retour
                        "2027-01-06, 2027-01-05,            , false", // pas encore emprunté
                        "2027-01-04, 2027-01-04, 2027-01-07, true", // rendu plus tard
                        "2027-01-03, 2027-01-04, 2027-01-04, false", // déjà rendu lundi
                        "2027-01-04,           , 2027-01-05, true" // rendu mardi
        })
        void tellsIfTheTaskWasPlanned(LocalDate createdOn, LocalDate dueDate,
                        LocalDate completedOn, boolean expected) {
                assertThat(PlannedTask.isPlannedOn(TUESDAY, createdOn, dueDate, completedOn))
                                .isEqualTo(expected);
        }

}
