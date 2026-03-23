package com.codereview.repository;

import com.codereview.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByGoogleId(String googleId);
    Optional<User> findByGithubId(String githubId);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
