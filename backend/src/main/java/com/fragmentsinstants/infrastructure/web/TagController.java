package com.fragmentsinstants.infrastructure.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fragmentsinstants.application.TagService;
import com.fragmentsinstants.infrastructure.persistence.TagEntity;
import com.fragmentsinstants.infrastructure.web.dto.TagDto.TagRequest;
import com.fragmentsinstants.infrastructure.web.dto.TagDto.TagResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping ("/tags")
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService){
        this.tagService = tagService;
    }

    private TagResponse toResponse(TagEntity tag){
        return TagResponse.from(tag);
    }

    @GetMapping ("")
    public List<TagResponse> getTags(){
        return tagService.getTags().stream().map(this::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse createTag(@Valid @RequestBody TagRequest request){
        TagEntity tag = tagService.createTag(request.name());
        return toResponse(tag);
    }

    @PutMapping ("/{id}")
    public TagResponse updateTag(@PathVariable Long id, @Valid @RequestBody TagRequest request){
        return toResponse(tagService.updateTag(id, request.name()));
    }

    @DeleteMapping ("/{id}")
    public void deleteTag(@PathVariable Long id){
    tagService.deleteTag(id);
    }

}
