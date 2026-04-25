package com.divami.familyleague.controller;

import com.divami.familyleague.dto.request.AssignRoleRequest;
import com.divami.familyleague.dto.request.CreateRoleRequest;
import com.divami.familyleague.dto.response.ApiResponse;
import com.divami.familyleague.dto.response.RoleResponse;
import com.divami.familyleague.entity.enums.RoleName;
import com.divami.familyleague.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Create roles and manage user role assignments — open to all")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    @Operation(summary = "Create a new role (ROLE_ADMIN or ROLE_USER)")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(
            @Valid @RequestBody CreateRoleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(roleService.createRole(request)));
    }

    @GetMapping
    @Operation(summary = "List all roles in the system")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getAllRoles()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a role by ID")
    public ResponseEntity<ApiResponse<RoleResponse>> getRoleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getRoleById(id)));
    }

    @PostMapping("/assign")
    @Operation(summary = "Assign a role to a user")
    public ResponseEntity<ApiResponse<RoleResponse>> assignRole(
            @Valid @RequestBody AssignRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.assignRoleToUser(request)));
    }

    @DeleteMapping("/users/{userId}/roles/{roleName}")
    @Operation(summary = "Remove a role from a user")
    public ResponseEntity<ApiResponse<Void>> removeRole(
            @PathVariable Long userId,
            @PathVariable RoleName roleName) {
        roleService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(ApiResponse.ok("Role removed from user", null));
    }

    @GetMapping("/users/{userId}")
    @Operation(summary = "List all roles assigned to a user")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getUserRoles(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok(roleService.getUserRoles(userId)));
    }
}
