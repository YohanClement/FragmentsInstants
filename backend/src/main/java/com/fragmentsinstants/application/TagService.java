package com.fragmentsinstants.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.persistence.TagRepository;
import com.fragmentsinstants.infrastructure.persistence.TaskEntity;
import com.fragmentsinstants.infrastructure.persistence.TaskRepository;

@Service
@Transactional
public class TagService {
    private final TagRepository tagRepository;
    private final TaskRepository taskRepository;

    public TagService(TagRepository tagRepository, TaskRepository taskRepository){
        this.tagRepository = tagRepository;
        this.taskRepository = taskRepository;
    }
    
    public TagEntity createTag(String name){
        if(name == null || name.isBlank()) throw new BusinessRuleException("L'étiquette n'a pas de nom");
        boolean alreadyPresent = tagRepository.findAll().stream().anyMatch(
            tag -> tag.getName().equalsIgnoreCase(name));
        if(alreadyPresent) throw new BusinessRuleException("L'étiquette est déjà présente");
        TagEntity tag = new TagEntity(name);
        return tagRepository.save(tag);
    }

    public TagEntity updateTag(Long id, String name){
        TagEntity tag = tagRepository.findById(id).orElseThrow();
        if(tag.isProtected()) throw new BusinessRuleException("L'étiquette est protégée");
        if(name == null || name.isBlank()) throw new BusinessRuleException("L'étiquette n'a pas de nom");
        boolean alreadyPresent = tagRepository.findAll().stream().anyMatch(
            autreTag -> !autreTag.getId().equals(id) &&
            autreTag.getName().equalsIgnoreCase(name));
        if(alreadyPresent) throw new BusinessRuleException("L'étiquette est déjà présente");
        tag.setName(name);
        return tagRepository.save(tag);
    }

    public void deleteTag(Long id){
        TagEntity tag = tagRepository.findById(id).orElseThrow();
        if(tag.isProtected()) throw new BusinessRuleException("Cette étiquette ne peut pas être supprimée");

        TagEntity tagAutre = tagRepository.findByNameIgnoreCase("Autre").orElseThrow();
        for(TaskEntity task : taskRepository.findByTagsContaining(tag)){
            task.getTags().remove(tag);
            if(task.getTags().isEmpty()) task.getTags().add(tagAutre);
        } 
        tagRepository.delete(tag);
    }

    public List<TagEntity> getTags(){
        return tagRepository.findAll();
    }

}
