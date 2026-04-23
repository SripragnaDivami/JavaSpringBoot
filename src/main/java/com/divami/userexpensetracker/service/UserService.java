package com.divami.userexpensetracker.service;

import java.util.List;

import com.divami.userexpensetracker.dto.UserDTO;

/**
 * Service interface for managing users.
 */
public interface UserService {

    UserDTO createUser(UserDTO dto);
    UserDTO getUserById(Long id);
    List<UserDTO> getAllUsers();
    UserDTO updateUser(Long id, UserDTO dto);
    void deleteUser(Long id);
}
