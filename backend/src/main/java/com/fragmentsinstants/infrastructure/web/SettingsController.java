package com.fragmentsinstants.infrastructure.web;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fragmentsinstants.application.SettingsService;
import com.fragmentsinstants.application.SettingsService.UpdatedSettings;
import com.fragmentsinstants.infrastructure.web.dto.SettingsDto.SettingsRequest;
import com.fragmentsinstants.infrastructure.web.dto.SettingsDto.SettingsResponse;


@RestController
@Transactional
@RequestMapping ("/settings")
public class SettingsController {
    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public SettingsResponse getSettings(){
        return SettingsResponse.from(settingsService.get());
    }

    @PutMapping
    public SettingsResponse updatePreferences(@RequestBody SettingsRequest request) {
        UpdatedSettings changements = new UpdatedSettings(
                request.focusDurationMinutes(),
                request.shortBreakDurationMinutes(),  
        request.longBreakDurationMinutes(),
        request.pomodorosBeforeLongBreak(),
        request.priorityCoefficientLow(), 
        request.priorityCoefficientNormal(),
        request.priorityCoefficientHigh(), 
        request.priorityCoefficientCritical(),
        request.soundNotificationsEnabled());
        return SettingsResponse.from(settingsService.update(changements));
    }
    
}
