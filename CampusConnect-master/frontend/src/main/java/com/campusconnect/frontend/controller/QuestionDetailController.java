package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.dto.QuestionDTO;
import com.campusconnect.frontend.service.QuestionService;
import com.campusconnect.frontend.util.SessionManager;
import com.campusconnect.frontend.util.SpringContextHolder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class QuestionDetailController {
    @Autowired
    private QuestionService questionService;
    
    @FXML
    private Label titleLabel;
    
    @FXML
    private Label descriptionLabel;
    
    @FXML
    private Label authorLabel;
    
    @FXML
    private Label dateLabel;
    
    @FXML
    private Label upvotesLabel;
    
    @FXML
    private ListView<String> answersList;
    
    @FXML
    private TextArea answerArea;
    
    @FXML
    private Label errorLabel;
    
    @FXML
    private Button submitAnswerButton;
    
    @FXML
    private Button deleteButton;
    
    private Long questionId;
    private QuestionDTO currentQuestion;
    
    @FXML
    public void initialize() {
        if (SessionManager.getCurrentUser() != null) {
            updateDeleteButtonVisibility();
        }
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
        loadQuestion();
    }
    
    private void updateDeleteButtonVisibility() {
        if (deleteButton != null && currentQuestion != null) {
            deleteButton.setVisible(SessionManager.getCurrentUser() != null && 
                currentQuestion.getUserId().equals(SessionManager.getCurrentUser().getId()));
        }
    }
    
    private void loadQuestion() {
        try {
            ResponseEntity<QuestionDTO> response = questionService.getQuestionById(questionId);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                currentQuestion = response.getBody();
                updateUI();
                updateDeleteButtonVisibility();
            }
        } catch (Exception e) {
            errorLabel.setText("Failed to load question: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateUI() {
        if (currentQuestion != null) {
            titleLabel.setText(currentQuestion.getTitle());
            descriptionLabel.setText(currentQuestion.getContent());
            authorLabel.setText("Posted by: " + currentQuestion.getAuthor());
            dateLabel.setText("Posted on: " + currentQuestion.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
            upvotesLabel.setText("Upvotes: " + currentQuestion.getUpvotes());
            
            // For now, using dummy answers. In a real app, this would come from the backend
            answersList.getItems().setAll(
                "This is a sample answer 1",
                "This is a sample answer 2"
            );
        }
    }
    
    @FXML
    private void handleSubmitAnswer() {
        errorLabel.setText("");
        if (SessionManager.getCurrentUser() == null) {
            errorLabel.setText("Please log in to submit an answer");
            return;
        }
        if (currentQuestion == null) {
            errorLabel.setText("No question loaded");
            return;
        }
        String answerText = answerArea.getText();
        if (answerText == null || answerText.trim().isEmpty()) {
            errorLabel.setText("Answer cannot be empty");
            return;
        }
        // TODO: Implement backend call to submit answer
        // For now, just add to the list
        answersList.getItems().add("You: " + answerText);
        answerArea.clear();
        errorLabel.setText("Answer submitted (not yet saved to backend)");
    }
    
    @FXML
    private void handleDelete() {
        if (SessionManager.getCurrentUser() == null) {
            errorLabel.setText("Please log in to delete questions");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Question");
        alert.setHeaderText("Are you sure you want to delete this question?");
        alert.setContentText("This action cannot be undone.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            try {
                ResponseEntity<Void> response = questionService.deleteQuestion(currentQuestion.getId());
                if (response.getStatusCode().is2xxSuccessful()) {
                    handleBack();
                }
            } catch (Exception e) {
                errorLabel.setText("Failed to delete question: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Home.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            errorLabel.setText("Failed to load home page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditQuestion() {
        handleEdit();
    }

    @FXML
    private void handleEdit() {
        if (SessionManager.getCurrentUser() == null) {
            errorLabel.setText("Please log in to edit questions");
            return;
        }
        
        if (currentQuestion == null || !currentQuestion.getUserId().equals(SessionManager.getCurrentUser().getId())) {
            errorLabel.setText("You can only edit your own questions");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EditQuestion.fxml"));
            loader.setControllerFactory(SpringContextHolder.getContext()::getBean);
            Parent root = loader.load();
            
            EditQuestionController controller = loader.getController();
            controller.setQuestionId(currentQuestion.getId());
            
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Failed to load edit page: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 