package com.campusconnect.backend.controller;

import com.campusconnect.backend.dto.UserDTO;
import com.campusconnect.backend.service.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserServiceImpl userService;

    @Autowired
    public UserController(UserServiceImpl userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public UserDTO login(@RequestBody UserDTO userDTO) {
        return userService.login(userDTO.getEmail(), userDTO.getPassword());
    }

    @PostMapping("/signup")
    public UserDTO signup(@RequestBody UserDTO userDTO) {
        return userService.signup(userDTO.getName(), userDTO.getEmail(), userDTO.getPassword());
    }
} 