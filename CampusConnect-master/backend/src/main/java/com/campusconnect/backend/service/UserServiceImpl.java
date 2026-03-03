package com.campusconnect.backend.service;

import com.campusconnect.backend.dto.UserDTO;
import com.campusconnect.backend.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl {
    private final List<User> users = new ArrayList<>();
    private Long nextId = 1L;

    public UserServiceImpl() {}

    public UserDTO login(String email, String password) {
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                UserDTO dto = new UserDTO(user.getName(), user.getEmail(), null);
                dto.setId(user.getId());
                return dto;
            }
        }
        return null;
    }

    public UserDTO signup(String name, String email, String password) {
        System.out.println("Signup request: name=" + name + ", email=" + email + ", password=" + password);
        for (User user : users) {
            System.out.println("Existing user: " + user.getEmail());
            if (user.getEmail() != null && user.getEmail().equals(email)) {
                return null;
            }
        }
        User newUser = new User(nextId++, name, email, password);
        users.add(newUser);
        UserDTO dto = new UserDTO(name, email, null);
        dto.setId(newUser.getId());
        return dto;
    }
} 