package com.fragmentsinstants.infrastructure.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

import jakarta.persistence.EntityManager;



@SpringBootTest (properties = "spring.datasource.url=jdbc:sqlite:target/tagDeletion-controller-test.db?foreign_keys=on")
@AutoConfigureMockMvc
@Transactional
class TagDeletionCascadeTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private TaskRepository taskRepository;
    @Autowired private TagRepository tagRepository;
    @Autowired private EntityManager entityManager;
    
    @Test
    void testDeletedTagTaskReassignedToAutre() throws Exception{
        TagEntity tag = tagRepository.save(new TagEntity("Ordures"));
        TaskEntity task = new TaskEntity("Poubelle");
        task.getTags().add(tag);
        taskRepository.save(task);

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(delete("/tags/{id}", tag.getId()))
        .andExpect(status().isOk());
        
        entityManager.flush();
        entityManager.clear();

        assertFalse(tagRepository.existsById(tag.getId()));
        TaskEntity newTask = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals(1, newTask.getTags().size());
        assertEquals("Autre", newTask.getTags().iterator().next().getName());
    }

     @Test
    void testDeletedTagTaskAsMoreThanOneTag() throws Exception{
        TagEntity tag = tagRepository.save(new TagEntity("Ordures"));
        TagEntity maison = tagRepository.findByNameIgnoreCase("Maison").orElseThrow();
        TaskEntity task = new TaskEntity("Poubelle");
        task.getTags().add(tag);
        task.getTags().add(maison);
        taskRepository.save(task);

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(delete("/tags/{id}", tag.getId()))
        .andExpect(status().isOk());
        
        entityManager.flush();
        entityManager.clear();

        assertFalse(tagRepository.existsById(tag.getId()));
        TaskEntity newTask = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals(1, newTask.getTags().size());
        assertEquals("Maison", newTask.getTags().iterator().next().getName());
    }
}
