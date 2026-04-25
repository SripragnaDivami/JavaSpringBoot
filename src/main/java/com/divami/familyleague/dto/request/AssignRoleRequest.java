package com.divami.familyleague.dto.request;

import com.divami.familyleague.entity.enums.RoleName;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignRoleRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Role name is required")
    private RoleName roleName;
}
