package com.codereview.service;

import com.codereview.dto.UserResponse;
import com.codereview.entity.User;
import com.codereview.entity.UserRole;
import com.codereview.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(String email, String username, String password, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already taken");
        }

        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setRole(UserRole.USER);

        return userRepository.save(user);
    }

    @Transactional
    public User findOrCreateGoogleUser(String email, String googleId, String name) {
        return userRepository.findByEmail(email)
            .orElseGet(() -> {
                User user = new User();
                user.setEmail(email);
                user.setUsername(email.split("@")[0]);
                user.setName(name);
                user.setGoogleId(googleId);
                user.setRole(UserRole.USER);
                user.setPassword("");
                return userRepository.save(user);
            });
    }

    @Transactional
    public User findOrCreateGithubUser(String githubId, String githubUsername, String email) {
        return userRepository.findByGithubId(githubId)
            .orElseGet(() -> {
                User user = new User();
                user.setGithubId(githubId);
                user.setGithubUsername(githubUsername);
                user.setUsername(githubUsername);
                user.setEmail(email);
                user.setRole(UserRole.USER);
                user.setPassword("");
                return userRepository.save(user);
            });
    }

    public User findById(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public boolean verifyPassword(User user, String password) {
        return passwordEncoder.matches(password, user.getPassword());
    }

    @Transactional
    public User updateGoogleToken(User user, String accessToken, String refreshToken) {
        user.setGoogleAccessToken(accessToken);
        user.setGoogleRefreshToken(refreshToken);
        return userRepository.save(user);
    }

    @Transactional
    public User updateGithubToken(User user, String token) {
        user.setGithubToken(token);
        return userRepository.save(user);
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getUsername(),
            user.getName(),
            user.getRole().toString(),
            user.getCreatedAt(),
            user.getGithubToken() != null && !user.getGithubToken().isEmpty(),
            user.getGoogleAccessToken() != null && !user.getGoogleAccessToken().isEmpty()
        );
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
            .stream()
            .map(this::toUserResponse)
            .collect(Collectors.toList());
    }
}
