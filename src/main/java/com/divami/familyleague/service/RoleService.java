package com.divami.familyleague.service;

import com.divami.familyleague.dto.request.AssignRoleRequest;
import com.divami.familyleague.dto.request.CreateRoleRequest;
import com.divami.familyleague.dto.response.RoleResponse;
import com.divami.familyleague.entity.enums.RoleName;

import java.util.List;

public interface RoleService {

    RoleResponse createRole(CreateRoleRequest request);

    List<RoleResponse> getAllRoles();

    RoleResponse getRoleById(Long id);

    RoleResponse assignRoleToUser(AssignRoleRequest request);

    void removeRoleFromUser(Long userId, RoleName roleName);

    List<RoleResponse> getUserRoles(Long userId);
}
