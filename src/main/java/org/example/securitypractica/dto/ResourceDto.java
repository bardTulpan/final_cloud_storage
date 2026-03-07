package org.example.securitypractica.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceDto {
    private String path;
    private String name;
    private Long size;
    private ResourceType type;

    public ResourceDto(String name, Long size, ResourceType type) {
        this.name = name;
        this.size = size;
        this.type = type;
    }

    public ResourceDto(String path, String name, ResourceType type) {
        this.path = path;
        this.name = name;
        this.type = type;
    }
}
