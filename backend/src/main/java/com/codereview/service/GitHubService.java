package com.codereview.service;

import com.codereview.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class GitHubService {

    private final RestTemplate restTemplate;

    @Value("${app.oauth2.github.webhook-secret}")
    private String webhookSecret;

    public boolean verifyWebhookSignature(String payload, String signature) {
        try {
            String[] parts = signature.split("=", 2);
            if (parts.length != 2) {
                return false;
            }

            String algorithm = parts[0];
            String expectedSignature = parts[1];

            if (!"sha256".equals(algorithm)) {
                return false;
            }

            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                webhookSecret.getBytes(StandardCharsets.UTF_8),
                0,
                webhookSecret.length(),
                "HmacSHA256"
            );
            mac.init(keySpec);

            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String computedSignature = bytesToHex(hash);

            return computedSignature.equalsIgnoreCase(expectedSignature);
        } catch (Exception e) {
            log.error("Webhook signature verification error: {}", e.getMessage());
            return false;
        }
    }

    public void postCommentOnPR(String owner, String repo, int prNumber, String comment, User user) {
        if (user.getGithubToken() == null || user.getGithubToken().isEmpty()) {
            throw new RuntimeException("GitHub token not found");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + user.getGithubToken());
            headers.set("Accept", "application/vnd.github.v3+json");
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> body = new HashMap<>();
            body.put("body", comment);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            String url = String.format(
                "https://api.github.com/repos/%s/%s/issues/%d/comments",
                owner, repo, prNumber
            );

            restTemplate.postForObject(url, entity, Map.class);
            log.info("Posted comment to GitHub PR: {}/{}/{}", owner, repo, prNumber);
        } catch (Exception e) {
            log.error("Failed to post GitHub comment: {}", e.getMessage());
            throw new RuntimeException("Failed to post comment to GitHub");
        }
    }

    public Map<String, Object> getPRDetails(String owner, String repo, int prNumber, User user) {
        if (user.getGithubToken() == null || user.getGithubToken().isEmpty()) {
            throw new RuntimeException("GitHub token not found");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + user.getGithubToken());
            headers.set("Accept", "application/vnd.github.v3+json");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            String url = String.format(
                "https://api.github.com/repos/%s/%s/pulls/%d",
                owner, repo, prNumber
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return response;
        } catch (Exception e) {
            log.error("Failed to get PR details: {}", e.getMessage());
            throw new RuntimeException("Failed to get PR details from GitHub");
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
