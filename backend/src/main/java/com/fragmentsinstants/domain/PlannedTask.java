package com.fragmentsinstants.domain;

import java.time.LocalDate;

public final class PlannedTask {
    private PlannedTask(){}

    public static boolean isPlannedOn(LocalDate day, LocalDate createdOn, LocalDate dueDate, LocalDate completedOn) {
        if(day.equals(completedOn)) return true;
        if (dueDate == null) return false;             // pas de date limite : pas valable
        if (createdOn.isAfter(day)) return false;       // pas encore créée
        if (dueDate.isAfter(day)) return false;       // déjà faite
        return completedOn == null || completedOn.isAfter(day); // pas encore terminées ce jour-là
    }
  
}
