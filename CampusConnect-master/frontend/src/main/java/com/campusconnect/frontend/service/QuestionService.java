package com.campusconnect.frontend.service;

import com.campusconnect.frontend.dto.QuestionDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.campusconnect.frontend.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class QuestionService {
    
    private static final Logger logger = LoggerFactory.getLogger(QuestionService.class);
    
    private final RestTemplate restTemplate;
    private final String baseUrl;
    
    @Autowired
    public QuestionService(RestTemplate restTemplate, @Value("${backend.base-url:http://localhost:8080}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl + "/api/questions";
        logger.info("QuestionService initialized with base URL: {}", this.baseUrl);
    }
    
    public ResponseEntity<List<QuestionDTO>> getAllQuestions() {
        logger.info("Fetching all questions from: {}", baseUrl);
        try {
            ResponseEntity<List<QuestionDTO>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<QuestionDTO>>() {}
            );
            logger.info("All questions response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Failed to fetch all questions: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    public ResponseEntity<QuestionDTO> getQuestionById(Long id) {
        logger.info("Fetching question by ID: {}", id);
        return restTemplate.getForEntity(baseUrl + "/" + id, QuestionDTO.class);
    }
    
    public ResponseEntity<QuestionDTO> postQuestion(QuestionDTO questionDTO) {
        logger.info("Posting question: {}", questionDTO.getTitle());
        try {
            ResponseEntity<QuestionDTO> response = restTemplate.postForEntity(baseUrl, questionDTO, QuestionDTO.class);
            logger.info("Post question response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Failed to post question: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    public ResponseEntity<QuestionDTO> updateQuestion(QuestionDTO questionDTO) {
        return restTemplate.exchange(
            baseUrl + "/" + questionDTO.getId(),
            HttpMethod.PUT,
            new org.springframework.http.HttpEntity<>(questionDTO),
            QuestionDTO.class
        );
    }
    
    public ResponseEntity<List<QuestionDTO>> getUserQuestions() {
        // Get current user ID from session
        Long userId = SessionManager.getCurrentUser() != null ? SessionManager.getCurrentUser().getId() : null;
        if (userId == null) {
            logger.warn("No user logged in, cannot fetch user questions");
            throw new IllegalStateException("User not logged in");
        }
        logger.info("Fetching questions for user ID: {}", userId);
        try {
            ResponseEntity<List<QuestionDTO>> response = restTemplate.exchange(
                baseUrl + "/user/" + userId,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<QuestionDTO>>() {}
            );
            logger.info("User questions response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            logger.error("Failed to fetch user questions: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    public ResponseEntity<QuestionDTO> upvoteQuestion(Long id) {
        logger.info("Upvoting question ID: {}", id);
        return restTemplate.postForEntity(baseUrl + "/" + id + "/upvote", null, QuestionDTO.class);
    }
    
    public ResponseEntity<QuestionDTO> downvoteQuestion(Long id) {
        logger.info("Downvoting question ID: {}", id);
        return restTemplate.postForEntity(baseUrl + "/" + id + "/downvote", null, QuestionDTO.class);
    }
    
    public ResponseEntity<Void> deleteQuestion(Long id) {
        return restTemplate.exchange(
            baseUrl + "/" + id,
            HttpMethod.DELETE,
            null,
            Void.class
        );
    }
    
    public ResponseEntity<List<QuestionDTO>> searchQuestions(String query) {
        logger.info("Searching questions with query: {}", query);
        return restTemplate.exchange(
            baseUrl + "/search?query=" + query,
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<List<QuestionDTO>>() {}
        );
    }
    
    public ResponseEntity<Void> postAnswer(Long questionId, String answer) {
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.TEXT_PLAIN);
        org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(answer, headers);
        return restTemplate.postForEntity(baseUrl + "/" + questionId + "/answers", entity, Void.class);
    }
    
    public List<String> getAnswers(Long questionId) {
        try {
            ResponseEntity<List<String>> response = restTemplate.exchange(
                baseUrl + "/" + questionId + "/answers",
                HttpMethod.GET,
                null,
                new org.springframework.core.ParameterizedTypeReference<List<String>>() {}
            );
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            logger.error("Failed to fetch answers for question {}: {}", questionId, e.getMessage());
        }
        return java.util.Collections.emptyList();
    }
} 