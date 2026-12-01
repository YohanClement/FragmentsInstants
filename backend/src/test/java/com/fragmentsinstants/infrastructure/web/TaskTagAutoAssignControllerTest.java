package com.fragmentsinstants.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import com.jayway.jsonpath.JsonPath;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;

@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/task-tagAutoAssign-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc 
@Transactional
class TaskTagAutoAssignControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TagRepository tagRepository;

    TagEntity tagEntity;

    Long AutreTagId;

    TagEntity tagAutre;

    Long myTagId;

    @BeforeEach 
    void createTaskEntity(){
        tagEntity = new TagEntity("Mytag");
        tagEntity.setDefault(false);
        tagRepository.save(tagEntity);
        myTagId = tagEntity.getId();

        tagAutre = tagRepository.findByNameIgnoreCase("autre").get();
        AutreTagId = tagAutre.getId();
    }
    
    @Test
    void testPutAddTagToTaskTaggedAutre() throws Exception {
        MvcResult resultat = mockMvc.perform(post("/tasks")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "title": "Mytask"       
            }
        """))
        .andExpect(status().isCreated())
        .andReturn();

        String json = resultat.getResponse().getContentAsString();
        Integer taskId = JsonPath.read(json, "$.id");

        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tags[0].name").value("Autre"));

        mockMvc.perform(put("/tasks/" + taskId)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "title": "Mytask",
                "tagIds": [%d, %d]
            }
        """.formatted(AutreTagId, myTagId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tags.length()").value(1))
        .andExpect(jsonPath("$.tags[*].name").value("Mytag"));
    }

    @Test
    void testPutRemoveLastTagReassignsAutre() throws Exception {
        MvcResult resultat = mockMvc.perform(post("/tasks")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "title": "Mytask",
                "tagIds": [%d]     
            }
        """.formatted(myTagId)))
        .andExpect(status().isCreated())
        .andReturn();

        String json = resultat.getResponse().getContentAsString();
        Integer taskId = JsonPath.read(json, "$.id");

        mockMvc.perform(get("/tasks/" + taskId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tags[0].name").value("Mytag"));

        mockMvc.perform(put("/tasks/" + taskId)
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {
                "title": "Mytask",
                "tagIds": []
            }
        """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.tags.length()").value(1))
        .andExpect(jsonPath("$.tags[*].name").value("Autre"));
    }

}
