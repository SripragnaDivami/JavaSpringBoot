package com.divami.userexpensetracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Category data transfer object")
public class CategoryDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated category ID — do not send in POST")
    @JsonProperty(access = Access.READ_ONLY)
    private Long id;

    @Schema(description = "Name of the category", example = "Food", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
