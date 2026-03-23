package com.codereview.repository;

import com.codereview.entity.CodeReview;
import com.codereview.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CodeReviewRepository extends JpaRepository<CodeReview, String> {
    List<CodeReview> findByUserOrderByCreatedAtDesc(User user);
    Page<CodeReview> findByUser(User user, Pageable pageable);
    List<CodeReview> findByUserAndPostedToGitHubFalse(User user);
}
