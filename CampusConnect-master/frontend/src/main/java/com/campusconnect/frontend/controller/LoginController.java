package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.dto.UserDTO;
import com.campusconnect.frontend.service.UserService;
import com.campusconnect.frontend.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Button signupButton;
    @FXML
    private Label errorLabel;

    @Autowired
    private UserService userService;

    @FXML
    public void initialize() {
        errorLabel.setWrapText(true);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            return;
        }
        
        try {
            ResponseEntity<UserDTO> response = userService.login(username, password);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                SessionManager.setCurrentUser(response.getBody());
                navigateToHome();
            } else {
                errorLabel.setText("Invalid username or password");
            }
        } catch (Exception e) {
            errorLabel.setText("Error logging in: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Signup.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            errorLabel.setText("Error loading signup page: " + e.getMessage());
        }
    }

    @FXML
    private void navigateToSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Signup.fxml"));
            loader.setControllerFactory(com.campusconnect.frontend.util.SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) signupButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            errorLabel.setText("Error loading signup page: " + e.getMessage());
        }
    }

    private void navigateToHome() {
        try {
            logger.info("Starting navigation to home page");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Home.fxml"));
            logger.info("Created FXMLLoader for Home.fxml");
            
            loader.setControllerFactory(com.campusconnect.frontend.util.SpringContextHolder.getContext()::getBean);
            logger.info("Set controller factory");
            
            Parent root = loader.load();
            logger.info("Loaded FXML");
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            logger.info("Got stage from login button");
            
            Scene scene = new Scene(root);
            logger.info("Created new scene");
            
            String cssPath = getClass().getResource("/styles/styles.css").toExternalForm();
            logger.info("CSS path: {}", cssPath);
            scene.getStylesheets().add(cssPath);
            logger.info("Added stylesheet");
            
            stage.setScene(scene);
            logger.info("Set scene on stage");
        } catch (Exception e) {
            logger.error("Failed to navigate to home page. Error: {}", e.getMessage(), e);
            errorLabel.setText("Failed to load home page: " + e.getMessage());
        }
    }
} 