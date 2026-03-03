package com.campusconnect.backend.controller;

import com.campusconnect.backend.dto.QuestionDTO;
import com.campusconnect.backend.service.QuestionServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionServiceImpl questionService;

    @Autowired
    public QuestionController(QuestionServiceImpl questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public List<QuestionDTO> getAllQuestions() {
        return questionService.getAllQuestions();
    }

    @GetMapping("/{id}")
    public QuestionDTO getQuestionById(@PathVariable Long id) {
        return questionService.getQuestionById(id);
    }

    @PostMapping
    public QuestionDTO postQuestion(@RequestBody QuestionDTO questionDTO) {
        return questionService.postQuestion(questionDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        boolean deleted = questionService.deleteQuestion(id);
        return deleted ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/upvote")
    public QuestionDTO upvoteQuestion(@PathVariable Long id) {
        return questionService.upvoteQuestion(id);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<QuestionDTO>> getQuestionsByUserId(@PathVariable Long userId) {
        List<QuestionDTO> questions = questionService.getQuestionsByUserId(userId);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/search")
    public List<QuestionDTO> searchQuestions(@RequestParam String query) {
        return questionService.searchQuestions(query);
    }

    @PostMapping("/{id}/downvote")
    public QuestionDTO downvoteQuestion(@PathVariable Long id) {
        return questionService.downvoteQuestion(id);
    }

    @PutMapping("/{id}")
    public QuestionDTO updateQuestion(@PathVariable Long id, @RequestBody QuestionDTO questionDTO) {
        return questionService.updateQuestion(id, questionDTO);
    }

    @PostMapping("/{id}/answers")
    public ResponseEntity<Void> postAnswer(@PathVariable Long id, @RequestBody String answer) {
        questionService.addAnswer(id, answer);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/answers")
    public List<String> getAnswers(@PathVariable Long id) {
        return questionService.getAnswers(id);
    }
} 