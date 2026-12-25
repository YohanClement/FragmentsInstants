package com.fragmentsinstants.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.MoodEntryRepository;


@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/MoodEntry-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
public class MoodEntryControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private MoodEntryRepository moodEntryRepository;
    
    @Test
    void testSecondPutSameDayUpdatesTheEntry() throws Exception{
        mockMvc.perform(put("/mood-entries/today")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "moodScore" : 4,
                "physicalFatigueScore" : 5,
                "mentalFatigueScore" : 7
            }
        """))
        .andExpect(status().isOk());

        mockMvc.perform(put("/mood-entries/today")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "moodScore" : 5,
                "physicalFatigueScore" : 6,
                "mentalFatigueScore" : 2
            }
        """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.moodScore").value(5))
        .andExpect(jsonPath("$.physicalFatigueScore").value(6))
        .andExpect(jsonPath("$.mentalFatigueScore").value(2));
    
        assertThat(moodEntryRepository.count()).isEqualTo(1);
    }

    @Test
    void testRefuseScoreAboveMaximum() throws Exception{

        mockMvc.perform(put("/mood-entries/today")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "moodScore" : 5,
                "physicalFatigueScore" : 8,
                "mentalFatigueScore" : 2
            }
        """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    
        assertThat(moodEntryRepository.count()).isEqualTo(0);
    }

    @Test
    void testRefuseScoreBelowMinimum() throws Exception{

        mockMvc.perform(put("/mood-entries/today")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "moodScore" : 5,
                "physicalFatigueScore" : 3,
                "mentalFatigueScore" : 0
            }
        """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    
        assertThat(moodEntryRepository.count()).isEqualTo(0);
    }

    @Test
    void getTodayWithoutEntryIsEmpty() throws Exception {
        mockMvc.perform(get("/mood-entries/today"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void getTodayReturnsTheSavedEntry() throws Exception {
        // On enregistre d'abord un relevé
        mockMvc.perform(put("/mood-entries/today")
        .contentType(MediaType.APPLICATION_JSON)
        .content(""" 
            {                 
                "moodScore" : 5,
                "physicalFatigueScore" : 6,
                "mentalFatigueScore" : 7
            }
        """))
        .andExpect(status().isOk());

        // Puis on le relit
        mockMvc.perform(get("/mood-entries/today"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.moodScore").value(5))
        .andExpect(jsonPath("$.physicalFatigueScore").value(6))
        .andExpect(jsonPath("$.mentalFatigueScore").value(7));
    }
    
}
