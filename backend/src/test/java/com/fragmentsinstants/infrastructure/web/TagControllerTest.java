package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;

@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/tag-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
class TagControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TagRepository tagRepository;

    Long tagId;

    @BeforeEach
    void prepare(){
      TagEntity tag = tagRepository.findByNameIgnoreCase("Autre").orElseThrow();
      tagId = tag.getId();  
    }

    @Test
    void testPostCustomTag() throws Exception{
        mockMvc.perform(post("/tags")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "name" : "CustomTag"
            }    
        """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNotEmpty())
        .andExpect(jsonPath("$.name").value("CustomTag"))
        .andExpect(jsonPath("$.isDefault").value(false))
        .andExpect(jsonPath("$.isProtected").value(false));
    }

    @Test
    void testPutProtectedTagIsRefused() throws Exception{
        mockMvc.perform(put("/tags/" + tagId)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "name" : "CustomTag"
            }
        """))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
        .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/tags"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.name == 'Autre')]").exists())
        .andExpect(jsonPath("$[?(@.isProtected == true)]").exists());
    }

    @Test
    void testDeleteRefusedOnProtectedTag() throws Exception {
        mockMvc.perform(delete("/tags/{id}", tagId))
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
            .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(get("/tags"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.name == 'Autre')]").exists())
        .andExpect(jsonPath("$[?(@.isProtected == true)]").exists());
    }

    @Test
    void testPostDuplicateAccentedTagIsRefused() throws Exception{
        mockMvc.perform(post("/tags")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "name" : "Épiderme"
            }    
        """))
        .andExpect(status().isCreated());

        mockMvc.perform(post("/tags")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "name" : "épiderme"
            }    
        """))
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.code").value("REGLE_METIER_VIOLEE"))
        .andExpect(jsonPath("$.message").isNotEmpty());

    }
}
