package com.divami.familyleague.service.impl;

import com.divami.familyleague.dto.request.AssignRoleRequest;
import com.divami.familyleague.dto.request.CreateRoleRequest;
import com.divami.familyleague.dto.response.RoleResponse;
import com.divami.familyleague.entity.Role;
import com.divami.familyleague.entity.User;
import com.divami.familyleague.entity.UserRole;
import com.divami.familyleague.entity.enums.RoleName;
import com.divami.familyleague.exception.DuplicateResourceException;
import com.divami.familyleague.exception.ResourceNotFoundException;
import com.divami.familyleague.repository.RoleRepository;
import com.divami.familyleague.repository.UserRepository;
import com.divami.familyleague.repository.UserRoleRepository;
import com.divami.familyleague.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository,
                           UserRoleRepository userRoleRepository,
                           UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public RoleResponse createRole(CreateRoleRequest request) {
        if (roleRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateResourceException("Role already exists: " + request.getName());
        }
        Role role = Role.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toResponse(roleRepository.save(role));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));
        return toResponse(role);
    }

    @Override
    public RoleResponse assignRoleToUser(AssignRoleRequest request) {
        User user = userRepository.findById(request.getUserId())
                .filter(u -> u.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Role not found: " + request.getRoleName() + ". Create it first via POST /api/admin/roles"));

        if (userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId())) {
            throw new DuplicateResourceException(
                    "User " + user.getUsername() + " already has role " + request.getRoleName());
        }

        userRoleRepository.save(UserRole.builder().user(user).role(role).build());
        return toResponse(role);
    }

    @Override
    public void removeRoleFromUser(Long userId, RoleName roleName) {
        if (roleName == RoleName.ROLE_USER) {
            long roleCount = userRoleRepository.findByUserId(userId).size();
            if (roleCount <= 1) {
                throw new IllegalStateException("Cannot remove ROLE_USER — user must retain at least one role");
            }
        }
        userRoleRepository.deleteByUserIdAndRoleName(userId, roleName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getUserRoles(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return userRoleRepository.findByUserId(userId).stream()
                .map(ur -> toResponse(ur.getRole()))
                .collect(Collectors.toList());
    }

    private RoleResponse toResponse(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .createdAt(role.getCreatedAt())
                .build();
    }
}
