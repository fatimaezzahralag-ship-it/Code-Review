package com.codereview.service;

import com.codereview.dto.AuthResponse;
import com.codereview.entity.User;
import com.codereview.security.JwtTokenProvider;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class OAuth2Service {

    private final UserService userService;
    private final RestTemplate restTemplate;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.oauth2.google.client-id}")
    private String googleClientId;

    @Value("${app.oauth2.google.client-secret}")
    private String googleClientSecret;

    @Value("${app.oauth2.google.redirect-uri}")
    private String googleRedirectUri;

    @Value("${app.oauth2.github.client-id}")
    private String githubClientId;

    @Value("${app.oauth2.github.client-secret}")
    private String githubClientSecret;

    @Value("${app.oauth2.github.redirect-uri}")
    private String githubRedirectUri;

    private boolean isConfigured(String value) {
        if (value == null) {
            return false;
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return !normalized.isBlank() && !normalized.startsWith("your_") && !normalized.contains("placeholder");
    }

    public String getGoogleAuthorizationUrl() {
        return String.format(
            "https://accounts.google.com/o/oauth2/v2/auth?client_id=%s&redirect_uri=%s&response_type=code&scope=%s",
            googleClientId,
            java.net.URLEncoder.encode(googleRedirectUri, java.nio.charset.StandardCharsets.UTF_8),
            java.net.URLEncoder.encode("openid email profile", java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    public String getGithubAuthorizationUrl() {
        return String.format(
            "https://github.com/login/oauth/authorize?client_id=%s&redirect_uri=%s&scope=%s",
            githubClientId,
            java.net.URLEncoder.encode(githubRedirectUri, java.nio.charset.StandardCharsets.UTF_8),
            java.net.URLEncoder.encode("user:email read:user", java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    public AuthResponse handleGoogleCallback(String code) throws Exception {
        String idToken = exchangeGoogleCodeForToken(code);
        User user = findOrCreateGoogleUser(idToken);
        return generateAuthResponse(user);
    }

    public AuthResponse handleGithubCallback(String code) throws Exception {
        String accessToken = exchangeGithubCodeForToken(code);
        User user = findOrCreateGithubUser(accessToken);
        user = userService.updateGithubToken(user, accessToken);
        return generateAuthResponse(user);
    }

    private String exchangeGoogleCodeForToken(String code) throws Exception {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", googleClientId);
        params.add("client_secret", googleClientSecret);
        params.add("redirect_uri", googleRedirectUri);
        params.add("grant_type", "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                "https://oauth2.googleapis.com/token",
                entity,
                Map.class
            );
            return (String) response.get("id_token");
        } catch (Exception e) {
            throw new RuntimeException("Failed to exchange Google code for token: " + e.getMessage());
        }
    }

    private User findOrCreateGoogleUser(String idToken) throws Exception {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
            new NetHttpTransport(),
            JacksonFactory.getDefaultInstance()
        )
            .setAudience(Collections.singletonList(googleClientId))
            .build();

        GoogleIdToken token = verifier.verify(idToken);
        if (token == null) {
            throw new Exception("Invalid Google ID token");
        }

        GoogleIdToken.Payload payload = token.getPayload();
        String email = payload.getEmail();
        String googleId = payload.getSubject();
        String name = (String) payload.get("name");

        return userService.findOrCreateGoogleUser(email, googleId, name);
    }

    private String exchangeGithubCodeForToken(String code) throws Exception {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", githubClientId);
        params.add("client_secret", githubClientSecret);
        params.add("code", code);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Accept", "application/json");
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                "https://github.com/login/oauth/access_token",
                entity,
                Map.class
            );
            return (String) response.get("access_token");
        } catch (Exception e) {
            throw new RuntimeException("Failed to exchange GitHub code for token: " + e.getMessage());
        }
    }

    private User findOrCreateGithubUser(String accessToken) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.set("Accept", "application/vnd.github.v3+json");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo = restTemplate.exchange(
            "https://api.github.com/user",
            org.springframework.http.HttpMethod.GET,
            entity,
            Map.class
        ).getBody();

        if (userInfo == null) {
            throw new RuntimeException("Failed to load GitHub user profile");
        }

        String githubUsername = (String) userInfo.get("login");
        String githubId = userInfo.get("id").toString();
        String email = (String) userInfo.get("email");

        return userService.findOrCreateGithubUser(githubId, githubUsername, email);
    }

    private AuthResponse generateAuthResponse(User user) {
        String accessToken = jwtTokenProvider.generateToken(
            user.getId(),
            user.getEmail(),
            user.getRole().toString()
        );
        
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return new AuthResponse(
            accessToken,
            refreshToken,
            user.getId(),
            user.getEmail(),
            user.getUsername(),
            user.getName(),
            user.getRole().toString()
        );
    }

    public Map<String, String> getAuthorizationUrls() {
        Map<String, String> urls = new HashMap<>();
        urls.put("google", isConfigured(googleClientId) ? getGoogleAuthorizationUrl() : null);
        urls.put("github", isConfigured(githubClientId) ? getGithubAuthorizationUrl() : null);
        return urls;
    }
}
