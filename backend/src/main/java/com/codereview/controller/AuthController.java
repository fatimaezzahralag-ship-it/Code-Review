package com.codereview.controller;

import com.codereview.dto.*;
import com.codereview.service.AuthService;
import com.codereview.service.OAuth2Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:3000"})
public class AuthController {

    private final AuthService authService;
    private final OAuth2Service oauth2Service;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        try {
            AuthResponse response = authService.register(
                request.getEmail(),
                request.getUsername(),
                request.getPassword(),
                request.getName()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Registration failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ErrorResponse(
                    "Registration failed",
                    e.getMessage(),
                    HttpStatus.BAD_REQUEST.value(),
                    LocalDateTime.now(),
                    httpRequest.getRequestURI()
                )
            );
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            AuthResponse response = authService.login(request.getEmail(), request.getPassword());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Login failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new ErrorResponse(
                    "Login failed",
                    e.getMessage(),
                    HttpStatus.UNAUTHORIZED.value(),
                    LocalDateTime.now(),
                    httpRequest.getRequestURI()
                )
            );
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody TokenRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request.getRefreshToken());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/oauth2/urls")
    public ResponseEntity<Map<String, String>> getOAuth2Urls() {
        return ResponseEntity.ok(oauth2Service.getAuthorizationUrls());
    }

    @GetMapping("/google/callback")
    public ResponseEntity<AuthResponse> googleCallback(@RequestParam String code) {
        try {
            AuthResponse response = oauth2Service.handleGoogleCallback(code);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Google callback failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/github/callback")
    public ResponseEntity<AuthResponse> githubCallback(@RequestParam String code) {
        try {
            AuthResponse response = oauth2Service.handleGithubCallback(code);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("GitHub callback failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
