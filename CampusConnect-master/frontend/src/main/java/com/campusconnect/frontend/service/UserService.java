package com.campusconnect.frontend.service;

import com.campusconnect.frontend.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    private final RestTemplate restTemplate;
    private final String baseUrl;
    
    @Autowired
    public UserService(RestTemplate restTemplate, @Value("${backend.base-url:http://localhost:8086}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl + "/api/users";
        logger.info("UserService initialized with base URL: {}", this.baseUrl);
    }
    
    public ResponseEntity<UserDTO> login(String username, String password) {
        logger.info("Attempting login for user: {}", username);
        try {
            ResponseEntity<UserDTO> response = restTemplate.postForEntity(baseUrl + "/login", 
                new LoginRequest(username, password), 
                UserDTO.class);
            logger.info("Login response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Login failed: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    public ResponseEntity<UserDTO> register(UserDTO userDTO, String password) {
        logger.info("Attempting registration for user: {}", userDTO.getUsername());
        try {
            UserDTO dto = new UserDTO();
            dto.setName(userDTO.getUsername());
            dto.setEmail(userDTO.getEmail());
            dto.setPassword(password);
            ResponseEntity<UserDTO> response = restTemplate.postForEntity(baseUrl + "/signup", dto, UserDTO.class);
            logger.info("Registration response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Registration failed: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    private static class LoginRequest {
        private String email;
        private String password;
        
        public LoginRequest(String username, String password) {
            this.email = username;
            this.password = password;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    private static class RegisterRequest {
        private String name;
        private String email;
        private String password;
        
        public RegisterRequest(String name, String email, String password) {
            this.name = name;
            this.email = email;
            this.password = password;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
}