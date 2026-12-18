package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticleCollect;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BlogArticleCollectRepository extends JpaRepository<BlogArticleCollect, Long> {
    Optional<BlogArticleCollect> findByArticleIdAndUserId(Long articleId, Long userId);
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);
    long countByArticleId(Long articleId);
    Page<BlogArticleCollect> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    void deleteByArticleId(Long articleId);
}
