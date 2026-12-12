package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/settings-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
public class SettingsControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetDefaultSettings() throws Exception{
        mockMvc.perform(get("/settings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.focusDurationMinutes").value(25))
        .andExpect(jsonPath("$.shortBreakDurationMinutes").value(5))
        .andExpect(jsonPath("$.longBreakDurationMinutes").value(15))
        .andExpect(jsonPath("$.pomodorosBeforeLongBreak").value(4))
        .andExpect(jsonPath("$.priorityCoefficientLow").value(1.0))
        .andExpect(jsonPath("$.priorityCoefficientNormal").value(1.25))
        .andExpect(jsonPath("$.priorityCoefficientHigh").value(1.5))
        .andExpect(jsonPath("$.priorityCoefficientCritical").value(2))
        .andExpect(jsonPath("$.soundNotificationsEnabled").value(true));
    }

    @Test
    void testPutNewSettings() throws Exception{
        mockMvc.perform(put("/settings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"soundNotificationsEnabled": false,
                "priorityCoefficientHigh": 3}
            """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.soundNotificationsEnabled").value(false))
        .andExpect(jsonPath("$.focusDurationMinutes").value(25))
        .andExpect(jsonPath("$.priorityCoefficientLow").value(1.0))
        .andExpect(jsonPath("$.priorityCoefficientHigh").value(3.0));

        mockMvc.perform(get("/settings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.soundNotificationsEnabled").value(false))
        .andExpect(jsonPath("$.priorityCoefficientHigh").value(3.0))
        .andExpect(jsonPath("$.focusDurationMinutes").value(25))
        .andExpect(jsonPath("$.priorityCoefficientLow").value(1.0));
    }

    @ParameterizedTest(name = "refuse {0} = {1}")
    @CsvSource({
    "priorityCoefficientHigh, 0",
    "priorityCoefficientHigh, -5",
    "longBreakDurationMinutes, 0",
    "longBreakDurationMinutes, -1"})
    void testPutBusinessRuleViolationSettings (String champ, int valeur) throws Exception{
        mockMvc.perform(put("/settings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"%s": %d}
            """.formatted(champ, valeur)))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
        .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/settings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.priorityCoefficientHigh").value(1.5))
        .andExpect(jsonPath("$.longBreakDurationMinutes").value(15));
    }
    
}
