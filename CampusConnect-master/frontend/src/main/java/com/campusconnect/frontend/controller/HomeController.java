package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.dto.QuestionDTO;
import com.campusconnect.frontend.service.QuestionService;
import com.campusconnect.frontend.util.SpringContextHolder;
import com.campusconnect.frontend.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.List;

@Controller
public class HomeController {
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);
    
    @Autowired
    private QuestionService questionService;
    
    @FXML
    private ListView<QuestionDTO> questionsList;
    
    @FXML
    private TextField searchField;
    
    @FXML
    private Label errorLabel;
    
    @FXML
    private Label userInfoLabel;
    
    @FXML
    public void initialize() {
        logger.info("Initializing HomeController");
        try {
            // Set user info
            if (SessionManager.getCurrentUser() != null) {
                userInfoLabel.setText("Welcome, " + SessionManager.getCurrentUser().getUsername() + "!");
            } else {
                userInfoLabel.setText("Welcome, Guest!");
            }
            
            loadQuestions();
            setupListView();
            logger.info("HomeController initialized successfully");
        } catch (Exception e) {
            logger.error("Error initializing HomeController: {}", e.getMessage(), e);
            errorLabel.setText("Error initializing home page: " + e.getMessage());
        }
    }
    
    private void loadQuestions() {
        try {
            logger.info("Attempting to load questions from backend");
            ResponseEntity<List<QuestionDTO>> response = questionService.getAllQuestions();
            logger.info("Received response from backend: {}", response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                questionsList.getItems().clear();
                questionsList.getItems().addAll(response.getBody());
                logger.info("Successfully loaded {} questions", response.getBody().size());
            } else {
                logger.warn("Received non-successful response: {}", response.getStatusCode());
                errorLabel.setText("Failed to load questions. Please try again later.");
            }
        } catch (Exception e) {
            logger.error("Error loading questions: {}", e.getMessage(), e);
            errorLabel.setText("Error loading questions: " + e.getMessage());
        }
    }
    
    private void setupListView() {
        questionsList.setCellFactory(lv -> new ListCell<QuestionDTO>() {
            private final VBox vbox = new VBox(5);
            private final Label label = new Label();
            private final ListView<String> answersList = new ListView<>();
            private final HBox buttonBox = new HBox(10);
            private final Button upvoteBtn = new Button("⬆️");
            private final Button downvoteBtn = new Button("⬇️");
            private final Button answerBtn = new Button("Answer");

            {
                buttonBox.setAlignment(Pos.CENTER_LEFT);
                buttonBox.getChildren().addAll(upvoteBtn, downvoteBtn, answerBtn);
                vbox.getChildren().addAll(label, buttonBox, answersList);
                vbox.setAlignment(Pos.CENTER_LEFT);
                upvoteBtn.setOnAction(e -> handleUpvote(getItem()));
                downvoteBtn.setOnAction(e -> handleDownvote(getItem()));
                answerBtn.setOnAction(e -> handleAnswer(getItem()));
                answersList.setMaxHeight(80);
            }

            @Override
            protected void updateItem(QuestionDTO question, boolean empty) {
                super.updateItem(question, empty);
                if (empty || question == null) {
                    setGraphic(null);
                } else {
                    label.setText(String.format("%s\nPosted by: %s | Upvotes: %d", 
                        question.getTitle(), 
                        question.getAuthor(), 
                        question.getUpvotes()));
                    // Fetch answers from backend
                    List<String> answers = questionService.getAnswers(question.getId());
                    answersList.getItems().setAll(answers);
                    setGraphic(vbox);
                }
            }
        });
    }
    
    private void handleUpvote(QuestionDTO question) {
        if (question != null) {
            try {
                ResponseEntity<QuestionDTO> response = questionService.upvoteQuestion(question.getId());
                if (response.getStatusCode().is2xxSuccessful()) {
                    loadQuestions(); // Reload questions to update the UI
                }
            } catch (Exception e) {
                errorLabel.setText("Failed to upvote: " + e.getMessage());
            }
        }
    }
    
    private void handleDownvote(QuestionDTO question) {
        if (question != null) {
            try {
                ResponseEntity<QuestionDTO> response = questionService.downvoteQuestion(question.getId());
                if (response.getStatusCode().is2xxSuccessful()) {
                    loadQuestions(); // Reload questions to update the UI
                }
            } catch (Exception e) {
                errorLabel.setText("Failed to downvote: " + e.getMessage());
            }
        }
    }
    
    private void handleAnswer(QuestionDTO question) {
        if (question != null) {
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
            }
        }
    }
    
    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            try {
                ResponseEntity<List<QuestionDTO>> response = questionService.searchQuestions(query);
                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    questionsList.getItems().clear();
                    questionsList.getItems().addAll(response.getBody());
                }
            } catch (Exception e) {
                errorLabel.setText("Error searching questions: " + e.getMessage());
            }
        } else {
            loadQuestions();
        }
    }
    
    @FXML
    public void handleAskQuestion() {
        logger.info("Ask Question button clicked");
        
        // Check if user is logged in
        if (SessionManager.getCurrentUser() == null) {
            logger.warn("No user logged in, cannot ask question");
            errorLabel.setText("You must be logged in to ask a question");
            return;
        }
        
        logger.info("User {} is asking a question", SessionManager.getCurrentUser().getUsername());
        
        try {
            logger.info("Loading AskQuestion.fxml");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AskQuestion.fxml"));
            logger.info("Setting controller factory");
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            logger.info("Loading FXML");
            Parent root = loader.load();
            logger.info("FXML loaded successfully");
            
            Stage stage = (Stage) questionsList.getScene().getWindow();
            Scene scene = new Scene(root);
            
            // Add CSS styles
            String cssPath = getClass().getResource("/styles/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
            
            stage.setScene(scene);
            logger.info("Scene set successfully");
        } catch (Exception e) {
            logger.error("Failed to load ask question page: {}", e.getMessage(), e);
            errorLabel.setText("Failed to load ask question page: " + e.getMessage());
        }
    }

    @FXML
    public void handleLogout() {
        SessionManager.clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            errorLabel.setText("Failed to logout: " + e.getMessage());
        }
    }

    @FXML
    public void handleProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Profile.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            Stage stage = (Stage) questionsList.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            errorLabel.setText("Failed to load profile page.");
        }
    }
} 