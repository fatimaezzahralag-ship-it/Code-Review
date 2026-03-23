package com.codereview.service;

import com.codereview.dto.CodeReviewRequest;
import com.codereview.dto.CodeReviewResponse;
import com.codereview.entity.CodeReview;
import com.codereview.entity.User;
import com.codereview.repository.CodeReviewRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class CodeReviewService {

    private final CodeReviewRepository codeReviewRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.python-service.base-url:http://localhost:8001}")
    private String pythonServiceUrl;

    @Transactional
    public CodeReviewResponse reviewCode(CodeReviewRequest request, User user) {
        if (request.getCode() == null || request.getCode().isEmpty()) {
            throw new RuntimeException("Code cannot be empty");
        }
        if (request.getCode().length() > 10_485_760) {
            throw new RuntimeException("Code size exceeds maximum limit");
        }

        String language = request.getLanguage() != null ? request.getLanguage() : "auto";

        log.info("Reviewing code for user: {}", user.getId());

        Map<String, Object> analysisResult = callPythonService(request.getCode(), language, request.getFocusAreas());

        CodeReview review = new CodeReview();
        review.setUser(user);
        review.setCode(request.getCode());
        review.setCodeSnippet(request.getCode().substring(0, Math.min(500, request.getCode().length())));
        review.setLanguage(language);
        review.setFilename(request.getFilename());

        try {
            review.setIssues(objectMapper.writeValueAsString(analysisResult.get("issues")));
            review.setSuggestions(objectMapper.writeValueAsString(analysisResult.get("suggestions")));
            review.setImprovements(objectMapper.writeValueAsString(analysisResult.get("improvements")));
        } catch (Exception e) {
            log.error("Failed to serialize analysis results: {}", e.getMessage());
        }

        review.setScore(((Number) analysisResult.getOrDefault("score", 0.0)).floatValue());
        review.setSummary((String) analysisResult.getOrDefault("summary", ""));

        CodeReview savedReview = codeReviewRepository.save(review);

        return toCodeReviewResponse(savedReview);
    }

    private Map<String, Object> callPythonService(String code, String language, List<String> focusAreas) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> payload = new HashMap<>();
            payload.put("code", code);
            payload.put("language", language);
            payload.put("focus_areas", focusAreas != null ? focusAreas : List.of());

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                pythonServiceUrl + "/api/review/code",
                entity,
                Map.class
            );

            return response != null ? response : getDefaultReviewResult();
        } catch (Exception e) {
            log.error("Python service error: {}", e.getMessage());
            return getDefaultReviewResult();
        }
    }

    private Map<String, Object> getDefaultReviewResult() {
        return Map.of(
            "issues", List.of(),
            "suggestions", List.of("Code review could not be completed. Please try again."),
            "improvements", List.of(),
            "score", 75.0,
            "summary", "Code review could not be completed. Please ensure the Python service is running."
        );
    }

    @Transactional(readOnly = true)
    public List<CodeReviewResponse> getUserReviews(User user) {
        List<CodeReview> reviews = codeReviewRepository.findByUserOrderByCreatedAtDesc(user);
        return reviews.stream().map(this::toCodeReviewResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<CodeReviewResponse> getUserReviewsPaginated(User user, Pageable pageable) {
        Page<CodeReview> reviews = codeReviewRepository.findByUser(user, pageable);
        return reviews.map(this::toCodeReviewResponse);
    }

    @Transactional(readOnly = true)
    public CodeReviewResponse getReviewById(String id, User user) {
        CodeReview review = codeReviewRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        return toCodeReviewResponse(review);
    }

    @Transactional
    public void deleteReview(String id, User user) {
        CodeReview review = codeReviewRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access");
        }

        codeReviewRepository.delete(review);
    }

    private CodeReviewResponse toCodeReviewResponse(CodeReview review) {
        CodeReviewResponse response = new CodeReviewResponse();
        response.setId(review.getId());
        response.setUserId(review.getUser().getId());
        response.setLanguage(review.getLanguage());
        response.setFilename(review.getFilename());
        response.setCodeSnippet(review.getCodeSnippet());
        response.setScore(review.getScore());
        response.setSummary(review.getSummary());
        response.setCreatedAt(review.getCreatedAt().toString());

        try {
            if (review.getIssues() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> issues = objectMapper.readValue(review.getIssues(), List.class);
                response.setIssues(issues);
            }
            if (review.getSuggestions() != null) {
                @SuppressWarnings("unchecked")
                List<String> suggestions = objectMapper.readValue(review.getSuggestions(), List.class);
                response.setSuggestions(suggestions);
            }
            if (review.getImprovements() != null) {
                @SuppressWarnings("unchecked")
                List<String> improvements = objectMapper.readValue(review.getImprovements(), List.class);
                response.setImprovements(improvements);
            }
        } catch (Exception e) {
            log.error("Error parsing review JSON: {}", e.getMessage());
        }

        return response;
    }
}
