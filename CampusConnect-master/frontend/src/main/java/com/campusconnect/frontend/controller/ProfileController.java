package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.service.QuestionService;
import com.campusconnect.frontend.service.UserService;
import com.campusconnect.frontend.dto.QuestionDTO;
import com.campusconnect.frontend.dto.UserDTO;
import com.campusconnect.frontend.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import com.campusconnect.frontend.util.SpringContextHolder;

import java.io.IOException;
import java.util.List;

@Controller
public class ProfileController {

    @FXML private Label nameLabel;
    @FXML private Label emailLabel;
    @FXML private Label questionsCountLabel;
    @FXML private Label upvotesCountLabel;
    @FXML private ListView<QuestionDTO> questionsList;
    @FXML private Label errorLabel;

    @Autowired private QuestionService questionService;
    @Autowired private UserService userService;

    @FXML
    public void initialize() {
        loadUserProfile();
        loadUserQuestions();
        setupQuestionList();
    }

    private void loadUserProfile() {
        UserDTO currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            nameLabel.setText("Name: " + currentUser.getUsername());
            emailLabel.setText("Email: " + currentUser.getEmail());
        } else {
            nameLabel.setText("Name: Not logged in");
            emailLabel.setText("Email: Not logged in");
            errorLabel.setText("You must be logged in to view your profile");
        }
    }

    private void loadUserQuestions() {
        UserDTO currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            errorLabel.setText("You must be logged in to view your questions");
            return;
        }

        try {
            ResponseEntity<List<QuestionDTO>> response = questionService.getUserQuestions();
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<QuestionDTO> questions = response.getBody();
                questionsList.getItems().setAll(questions);
                updateStats(questions);
                
                if (questions.isEmpty()) {
                    errorLabel.setText("You haven't asked any questions yet. Click 'Ask New Question' to get started!");
                } else {
                    errorLabel.setText(""); // Clear any previous error messages
                }
            } else {
                errorLabel.setText("Failed to load questions. Please try again.");
            }
        } catch (Exception e) {
            errorLabel.setText("Failed to load questions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateStats(List<QuestionDTO> questions) {
        int totalUpvotes = questions.stream()
                .mapToInt(QuestionDTO::getUpvotes)
                .sum();
        questionsCountLabel.setText("Questions: " + questions.size());
        upvotesCountLabel.setText("Total Upvotes: " + totalUpvotes);
    }

    private void setupQuestionList() {
        questionsList.setCellFactory(lv -> new ListCell<QuestionDTO>() {
            @Override
            protected void updateItem(QuestionDTO question, boolean empty) {
                super.updateItem(question, empty);
                if (empty || question == null) {
                    setText(null);
                } else {
                    setText(String.format("%s (%d upvotes) - %s", 
                        question.getTitle(), 
                        question.getUpvotes(),
                        question.getCreatedAt() != null ? question.getCreatedAt().toString() : "No date"));
                }
            }
        });

        questionsList.setOnMouseClicked(event -> {
            QuestionDTO selectedQuestion = questionsList.getSelectionModel().getSelectedItem();
            if (selectedQuestion != null) {
                handleQuestionClick(selectedQuestion);
            }
        });
    }

    @FXML
    private void handleQuestionClick(QuestionDTO question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/QuestionDetail.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            QuestionDetailController controller = loader.getController();
            controller.setQuestionId(question.getId());
            
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            errorLabel.setText("Failed to load question details: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAskQuestion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AskQuestion.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            errorLabel.setText("Failed to load ask question page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Home.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            errorLabel.setText("Failed to load home page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            errorLabel.setText("Failed to logout: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 