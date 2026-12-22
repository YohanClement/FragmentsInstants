package com.fragmentsinstants.infrastructure.web.dto;

import com.fragmentsinstants.infrastructure.persistence.TagEntity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TagDto {
    private TagDto(){}

    public record TagRequest(@NotBlank @Size(max= 100) String name){}

    public record TagResponse(Long id, String name, boolean isDefault, boolean isProtected) {
        public static TagResponse from(TagEntity tag) {
            return new TagResponse(
                tag.getId(), 
                tag.getName(), 
                tag.isDefault(), 
                tag.isProtected()
            );
        }
    }
    
}
