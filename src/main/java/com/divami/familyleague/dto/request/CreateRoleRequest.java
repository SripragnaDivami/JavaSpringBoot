package com.divami.familyleague.dto.request;

import com.divami.familyleague.entity.enums.RoleName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRoleRequest {

    @NotNull(message = "Role name is required")
    private RoleName name;

    private String description;
}
