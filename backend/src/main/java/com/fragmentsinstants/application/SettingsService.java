package com.fragmentsinstants.application;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.SettingsEntity;
import com.fragmentsinstants.infrastructure.persistence.SettingsRepository;


@Service
@Transactional
public class SettingsService {
    private static final Long SETTINGS_ID = 1L;
    private final SettingsRepository settingsRepository;

    public SettingsService(SettingsRepository settingsRepository){
        this.settingsRepository = settingsRepository;
    }

    public SettingsEntity get(){
        return settingsRepository.findById(SETTINGS_ID).orElseThrow();
    }
    
    public record UpdatedSettings(
        Integer focusDurationMinutes,
        Integer shortBreakDurationMinutes,
        Integer longBreakDurationMinutes,
        Integer pomodorosBeforeLongBreak,
        BigDecimal priorityCoefficientLow,
        BigDecimal priorityCoefficientNormal,
        BigDecimal priorityCoefficientHigh,
        BigDecimal priorityCoefficientCritical,
        Boolean soundNotificationsEnabled) {
    }

    public SettingsEntity update(UpdatedSettings changes) {
        verifierPositif(changes.focusDurationMinutes(), "la durée de concentration (minutes)");
        verifierPositif(changes.shortBreakDurationMinutes(), "la durée des pauses courtes (minutes)");
        verifierPositif(changes.longBreakDurationMinutes(), "la durée des pauses longues (minutes)");
        verifierPositif(changes.pomodorosBeforeLongBreak(), "le nombre de pomodoros avant une pause longue");
        verifierPositif(changes.priorityCoefficientLow(), "le coefficient de priorité basse");
        verifierPositif(changes.priorityCoefficientNormal(), "le coefficient de priorité normale");
        verifierPositif(changes.priorityCoefficientHigh(), "le coefficient de priorité haute");
        verifierPositif(changes.priorityCoefficientCritical(), "le coefficient de priorité critique");
        
        SettingsEntity settings = get();
        if (changes.focusDurationMinutes() != null) settings.setFocusDurationMinutes(changes.focusDurationMinutes());
        if (changes.shortBreakDurationMinutes() != null) settings.setShortBreakDurationMinutes(changes.shortBreakDurationMinutes());
        if (changes.longBreakDurationMinutes() != null) settings.setLongBreakDurationMinutes(changes.longBreakDurationMinutes());
        if (changes.pomodorosBeforeLongBreak() != null) settings.setPomodorosBeforeLongBreak(changes.pomodorosBeforeLongBreak());
        if (changes.priorityCoefficientNormal() != null) settings.setPriorityCoefficientNormal(changes.priorityCoefficientNormal());
        if (changes.priorityCoefficientHigh() != null) settings.setPriorityCoefficientHigh(changes.priorityCoefficientHigh());
        if (changes.priorityCoefficientLow() != null) settings.setPriorityCoefficientLow(changes.priorityCoefficientLow());
        if (changes.priorityCoefficientCritical() != null) settings.setPriorityCoefficientCritical(changes.priorityCoefficientCritical());
        if (changes.soundNotificationsEnabled() != null) settings.setSoundNotificationsEnabled(changes.soundNotificationsEnabled());
        
        return settings;
    }

    private void verifierPositif(Integer valeur, String nom) {
        if (valeur != null && valeur <= 0) {
            throw new BusinessRuleException("Merci de choisir une valeur supérieure à zéro pour " + nom + '.');
        }
    }

    private void verifierPositif(BigDecimal valeur, String nom) {
        if (valeur != null && valeur.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Merci de choisir une valeur supérieure à zéro pour " + nom + '.');
        }
    }
}
