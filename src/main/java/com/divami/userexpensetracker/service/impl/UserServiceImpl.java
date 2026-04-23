package com.divami.userexpensetracker.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.divami.userexpensetracker.dto.UserDTO;
import com.divami.userexpensetracker.entity.User;
import com.divami.userexpensetracker.exception.ResourceNotFoundException;
import com.divami.userexpensetracker.repository.UserRepository;
import com.divami.userexpensetracker.service.BaseService;
import com.divami.userexpensetracker.service.UserService;

@Service
public class UserServiceImpl extends BaseService implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDTO createUser(UserDTO dto) {
        logger.info("Creating new user with email: {}", dto.getEmail());
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        User saved = userRepository.save(user);
        logger.info("User created successfully with id: {}", saved.getId());
        return mapToDTO(saved);
    }

    @Override
    public UserDTO getUserById(Long id) {
        logger.info("Fetching user by id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", id);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
        logger.info("User found: {}", user.getEmail());
        return mapToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        logger.info("Fetching all users");
        List<UserDTO> users = userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
        logger.info("Total users found: {}", users.size());
        return users;
    }

    @Override
    public UserDTO updateUser(Long id, UserDTO dto) {
        logger.info("Updating user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", id);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        User updated = userRepository.save(user);
        logger.info("User updated successfully with id: {}", updated.getId());
        return mapToDTO(updated);
    }

    @Override
    public void deleteUser(Long id) {
        logger.info("Deleting user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("User not found with id: {}", id);
                    return new ResourceNotFoundException("User not found with id: " + id);
                });
        userRepository.delete(user);
        logger.info("User deleted successfully with id: {}", id);
    }

    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}
