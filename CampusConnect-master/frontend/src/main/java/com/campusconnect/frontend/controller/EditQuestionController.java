package com.campusconnect.frontend.controller;

import com.campusconnect.frontend.dto.QuestionDTO;
import com.campusconnect.frontend.service.QuestionService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
public class EditQuestionController {
    
    @FXML
    private TextField titleField;
    
    @FXML
    private TextArea contentArea;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    @FXML
    private Label errorLabel;
    
    @Autowired
    private QuestionService questionService;
    
    private Long questionId;
    
    public void setQuestionId(Long id) {
        this.questionId = id;
        loadQuestion();
    }
    
    private void loadQuestion() {
        try {
            QuestionDTO question = questionService.getQuestionById(questionId).getBody();
            if (question != null) {
                titleField.setText(question.getTitle());
                contentArea.setText(question.getContent());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String description = contentArea.getText().trim();
        errorLabel.setText("");
        if (title.isEmpty() || description.isEmpty()) {
            errorLabel.setText("Title and description cannot be empty");
            return;
        }
        QuestionDTO question = new QuestionDTO();
        question.setId(questionId);
        question.setTitle(title);
        question.setContent(description);
        try {
            questionService.updateQuestion(question);
            closeWindow();
        } catch (Exception e) {
            errorLabel.setText("Failed to update question: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
    
    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
} 