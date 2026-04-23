package com.divami.userexpensetracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User data transfer object")
public class UserDTO {

    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "Auto-generated user ID — do not send in POST/PUT")
    @JsonProperty(access = Access.READ_ONLY)
    private Long id;

    @Schema(description = "Full name of the user", example = "John Doe", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Email address of the user", example = "john@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
