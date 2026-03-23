package com.codereview.controller;

import com.codereview.entity.User;
import com.codereview.security.UserPrincipal;
import com.codereview.service.GitHubService;
import com.codereview.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/github")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class GitHubController {

    private static final Logger log = LoggerFactory.getLogger(GitHubController.class);

    private final GitHubService gitHubService;
    private final UserService userService;

    public GitHubController(GitHubService gitHubService, UserService userService) {
        this.gitHubService = gitHubService;
        this.userService = userService;
    }

    @PostMapping("/pr/comment")
    public ResponseEntity<Map<String, String>> postPRComment(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());

            String owner = (String) request.get("owner");
            String repo = (String) request.get("repo");
            int prNumber = ((Number) request.get("pr_number")).intValue();
            String comment = (String) request.get("comment");

            gitHubService.postCommentOnPR(owner, repo, prNumber, comment, user);

            return ResponseEntity.ok(Map.of("message", "Comment posted successfully"));
        } catch (Exception e) {
            log.error("Post PR comment error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/pr/{owner}/{repo}/{prNumber}")
    public ResponseEntity<Map<String, Object>> getPRDetails(
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int prNumber,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User user = userService.findById(principal.getId());
            Map<String, Object> prDetails = gitHubService.getPRDetails(owner, repo, prNumber, user);
            return ResponseEntity.ok(prDetails);
        } catch (Exception e) {
            log.error("Get PR details error: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, String>> githubWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Hub-Signature-256") String signature) {
        try {
            if (!gitHubService.verifyWebhookSignature(payload, signature)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid signature"));
            }

            log.info("GitHub webhook received and verified");
            return ResponseEntity.ok(Map.of("message", "Webhook processed"));
        } catch (Exception e) {
            log.error("GitHub webhook error: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}
