package com.fragmentsinstants.infrastructure.web.dto;

import java.math.BigDecimal;

import com.fragmentsinstants.infrastructure.persistence.SettingsEntity;

public final class SettingsDto {
    private SettingsDto(){}

    public record SettingsRequest(
        Integer focusDurationMinutes,
        Integer shortBreakDurationMinutes,
        Integer longBreakDurationMinutes,
        Integer pomodorosBeforeLongBreak,
        BigDecimal priorityCoefficientLow,
        BigDecimal priorityCoefficientNormal,
        BigDecimal priorityCoefficientHigh,
        BigDecimal priorityCoefficientCritical,
        Boolean soundNotificationsEnabled) {}

    public record SettingsResponse(
        Integer focusDurationMinutes,
        Integer shortBreakDurationMinutes,
        Integer longBreakDurationMinutes,
        Integer pomodorosBeforeLongBreak,
        BigDecimal priorityCoefficientLow,
        BigDecimal priorityCoefficientNormal,
        BigDecimal priorityCoefficientHigh,
        BigDecimal priorityCoefficientCritical,
        Boolean soundNotificationsEnabled) {
            public static SettingsResponse from (SettingsEntity settings){
                return new SettingsResponse(
                    settings.getFocusDurationMinutes(),
                    settings.getShortBreakDurationMinutes(),
                    settings.getLongBreakDurationMinutes(),
                    settings.getPomodorosBeforeLongBreak(),
                    settings.getPriorityCoefficientLow(),
                    settings.getPriorityCoefficientNormal(),
                    settings.getPriorityCoefficientHigh(),
                    settings.getPriorityCoefficientCritical(),
                    settings.getSoundNotificationsEnabled());
            }
        }
    
}
