package com.codereview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String email;
    private String username;
    private String name;
    private String role;
    private LocalDateTime createdAt;
    private boolean githubConnected;
    private boolean googleConnected;
}
