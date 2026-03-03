package com.campusconnect.backend.service;

import com.campusconnect.backend.dto.QuestionDTO;
import com.campusconnect.backend.model.Question;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionServiceImpl {
    private final List<Question> questions = new ArrayList<>();
    private Long nextId = 1L;

    public QuestionServiceImpl() {}

    public List<QuestionDTO> getAllQuestions() {
        List<QuestionDTO> dtos = new ArrayList<>();
        for (Question q : questions) {
            QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
            dto.setId(q.getId());
            dto.setUpvotes(q.getUpvotes());
            dtos.add(dto);
        }
        return dtos;
    }

    public QuestionDTO getQuestionById(Long id) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            }
        }
        return null;
    }

    public QuestionDTO postQuestion(QuestionDTO dto) {
        Question q = new Question(nextId++, dto.getTitle(), dto.getDescription(), dto.getUserId());
        questions.add(q);
        QuestionDTO responseDto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
        responseDto.setId(q.getId());
        responseDto.setUpvotes(q.getUpvotes());
        return responseDto;
    }

    public boolean deleteQuestion(Long id) {
        return questions.removeIf(q -> q.getId().equals(id));
    }

    public QuestionDTO upvoteQuestion(Long id) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                q.setUpvotes(q.getUpvotes() + 1);
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            }
        }
        return null;
    }

    public List<QuestionDTO> getQuestionsByUserId(Long userId) {
        return questions.stream()
            .filter(q -> q.getUserId().equals(userId))
            .map(q -> {
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            })
            .collect(Collectors.toList());
    }

    public List<QuestionDTO> searchQuestions(String query) {
        String lowerQuery = query.toLowerCase();
        return questions.stream()
            .filter(q -> q.getTitle().toLowerCase().contains(lowerQuery) || 
                        q.getDescription().toLowerCase().contains(lowerQuery))
            .map(q -> {
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            })
            .collect(Collectors.toList());
    }

    public QuestionDTO downvoteQuestion(Long id) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                q.setUpvotes(q.getUpvotes() - 1);
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            }
        }
        return null;
    }

    public QuestionDTO updateQuestion(Long id, QuestionDTO questionDTO) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                q.setTitle(questionDTO.getTitle());
                q.setDescription(questionDTO.getDescription());
                QuestionDTO dto = new QuestionDTO(q.getTitle(), q.getDescription(), q.getUserId());
                dto.setId(q.getId());
                dto.setUpvotes(q.getUpvotes());
                return dto;
            }
        }
        return null;
    }

    public void addAnswer(Long id, String answer) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                q.getAnswers().add(answer);
                break;
            }
        }
    }

    public java.util.List<String> getAnswers(Long id) {
        for (Question q : questions) {
            if (q.getId().equals(id)) {
                return q.getAnswers();
            }
        }
        return new java.util.ArrayList<>();
    }
} 