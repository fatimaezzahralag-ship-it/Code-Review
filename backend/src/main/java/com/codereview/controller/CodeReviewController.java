package com.codereview.controller;

import com.codereview.dto.CodeReviewRequest;
import com.codereview.dto.CodeReviewResponse;
import com.codereview.dto.ErrorResponse;
import com.codereview.entity.User;
import com.codereview.security.UserPrincipal;
import com.codereview.service.CodeReviewService;
import com.codereview.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class CodeReviewController {

    private static final Logger log = LoggerFactory.getLogger(CodeReviewController.class);

    private final CodeReviewService codeReviewService;
    private final UserService userService;

    public CodeReviewController(CodeReviewService codeReviewService, UserService userService) {
        this.codeReviewService = codeReviewService;
        this.userService = userService;
    }

    @PostMapping("/code")
    public ResponseEntity<CodeReviewResponse> reviewCode(
            @Valid @RequestBody CodeReviewRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            CodeReviewResponse response = codeReviewService.reviewCode(request, user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Code review error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PostMapping("/file")
    public ResponseEntity<Object> reviewFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String filename,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest httpRequest) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new ErrorResponse(
                        "File review failed",
                        "Uploaded file is empty",
                        HttpStatus.BAD_REQUEST.value(),
                        LocalDateTime.now(),
                        httpRequest.getRequestURI()
                    )
                );
            }

            User user = userService.findById(principal.getId());
            String code = new String(file.getBytes(), StandardCharsets.UTF_8);
            String resolvedFilename = filename != null ? filename : file.getOriginalFilename();

            CodeReviewRequest request = new CodeReviewRequest();
            request.setCode(code);
            request.setLanguage(language);
            request.setFilename(resolvedFilename);

            CodeReviewResponse response = codeReviewService.reviewCode(request, user);
            return ResponseEntity.ok(response);
        } catch (java.io.IOException | RuntimeException e) {
            log.error("File review error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ErrorResponse(
                    "File review failed",
                    e.getMessage(),
                    HttpStatus.BAD_REQUEST.value(),
                    LocalDateTime.now(),
                    httpRequest.getRequestURI()
                )
            );
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<CodeReviewResponse>> getReviewHistory(
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            List<CodeReviewResponse> reviews = codeReviewService.getUserReviews(user);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            log.error("Get review history error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/history/paginated")
    public ResponseEntity<Page<CodeReviewResponse>> getReviewHistoryPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            Pageable pageable = PageRequest.of(page, size);
            Page<CodeReviewResponse> reviews = codeReviewService.getUserReviewsPaginated(user, pageable);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            log.error("Get review history paginated error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<CodeReviewResponse> getReviewDetails(
            @PathVariable String reviewId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            CodeReviewResponse review = codeReviewService.getReviewById(reviewId, user);
            return ResponseEntity.ok(review);
        } catch (Exception e) {
            log.error("Get review details error: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Map<String, String>> deleteReview(
            @PathVariable String reviewId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            codeReviewService.deleteReview(reviewId, user);
            return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
        } catch (Exception e) {
            log.error("Delete review error: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
