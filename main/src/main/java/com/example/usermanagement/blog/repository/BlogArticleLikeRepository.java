package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticleLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlogArticleLikeRepository extends JpaRepository<BlogArticleLike, Long> {
    Optional<BlogArticleLike> findByArticleIdAndUserId(Long articleId, Long userId);
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);
    long countByArticleId(Long articleId);
    Page<BlogArticleLike> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    void deleteByArticleId(Long articleId);
}
