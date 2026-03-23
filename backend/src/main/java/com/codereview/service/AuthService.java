package com.codereview.service;

import com.codereview.dto.AuthResponse;
import com.codereview.entity.User;
import com.codereview.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(String email, String username, String password, String name) {
        User user = userService.registerUser(email, username, password, name);
        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(String email, String password) {
        User user = userService.findByEmail(email);
        
        if (!userService.verifyPassword(user, password)) {
            throw new RuntimeException("Invalid credentials");
        }

        return generateAuthResponse(user);
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        String userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userService.findById(userId);
        
        return generateAuthResponse(user);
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
}
