package com.divami.userexpensetracker.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divami.userexpensetracker.dto.UserDTO;
import com.divami.userexpensetracker.service.UserService;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userservice;

    public UserController(UserService userservice) {
        this.userservice = userservice;
    }

    @PostMapping("/createUser")
    public ResponseEntity<UserDTO> createUser(@RequestBody UserDTO dto) {
        logger.info("Received request to create user: {}", dto.getEmail());
        return ResponseEntity.ok(userservice.createUser(dto));
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> getUsers() {
        logger.info("Received request to fetch all users");
        return ResponseEntity.ok(userservice.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        logger.info("Received request to fetch user by id: {}", id);
        return ResponseEntity.ok(userservice.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
        logger.info("Received request to update user id: {}", id);
        return ResponseEntity.ok(userservice.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        logger.info("Received request to delete user id: {}", id);
        userservice.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully with id: " + id);
    }
}
