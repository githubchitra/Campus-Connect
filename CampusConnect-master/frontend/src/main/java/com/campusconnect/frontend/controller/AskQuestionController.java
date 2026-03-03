package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.dto.QuestionDTO;
import com.campusconnect.frontend.service.QuestionService;
import com.campusconnect.frontend.util.SessionManager;
import com.campusconnect.frontend.util.SpringContextHolder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class AskQuestionController {
    
    private static final Logger logger = LoggerFactory.getLogger(AskQuestionController.class);
    
    @FXML
    private TextField titleField;
    
    @FXML
    private TextArea contentArea;
    
    @FXML
    private Button submitButton;
    
    @FXML
    private Button cancelButton;
    
    @Autowired
    private QuestionService questionService;
    
    @FXML
    public void initialize() {
        logger.info("AskQuestionController initialized");
        
        // Check if user is logged in
        if (SessionManager.getCurrentUser() == null) {
            logger.warn("No user logged in, redirecting to login");
            showAlert("Error", "You must be logged in to ask a question");
            navigateToLogin();
            return;
        }
        
        logger.info("User logged in: {}", SessionManager.getCurrentUser().getUsername());
        
        submitButton.setOnAction(event -> handleSubmit());
        cancelButton.setOnAction(event -> handleCancel());
        
        logger.info("AskQuestionController initialization completed");
    }
    
    @FXML
    public void handleSubmit() {
        logger.info("Submit button clicked");
        
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        
        if (title.isEmpty() || content.isEmpty()) {
            showAlert("Error", "Please fill in all fields");
            return;
        }
        
        // Check if user is logged in
        if (SessionManager.getCurrentUser() == null) {
            showAlert("Error", "You must be logged in to ask a question");
            navigateToLogin();
            return;
        }
        
        logger.info("Creating question with title: {}", title);
        
        QuestionDTO questionDTO = new QuestionDTO();
        questionDTO.setTitle(title);
        questionDTO.setContent(content);
        questionDTO.setUserId(SessionManager.getCurrentUser().getId());
        
        try {
            ResponseEntity<QuestionDTO> response = questionService.postQuestion(questionDTO);
            if (response.getStatusCode().is2xxSuccessful()) {
                showAlert("Success", "Question posted successfully!");
                navigateToHome();
            } else {
                showAlert("Error", "Failed to post question. Please try again.");
            }
        } catch (Exception e) {
            logger.error("Error posting question: {}", e.getMessage(), e);
            showAlert("Error", "Error posting question: " + e.getMessage());
        }
    }
    
    @FXML
    public void handleCancel() {
        logger.info("Cancel button clicked");
        navigateToHome();
    }
    
    private void navigateToHome() {
        try {
            logger.info("Navigating to home page");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Home.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            logger.error("Failed to navigate to home page: {}", e.getMessage(), e);
            showAlert("Error", "Failed to navigate to home page: " + e.getMessage());
        }
    }
    
    private void navigateToLogin() {
        try {
            logger.info("Navigating to login page");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) submitButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            logger.error("Failed to navigate to login page: {}", e.getMessage(), e);
            showAlert("Error", "Failed to navigate to login page: " + e.getMessage());
        }
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 