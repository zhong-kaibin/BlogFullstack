package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticleView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BlogArticleViewRepository extends JpaRepository<BlogArticleView, Long> {
    Page<BlogArticleView> findByArticleIdOrderByViewedAtDesc(Long articleId, Pageable pageable);
    Page<BlogArticleView> findByUserIdOrderByViewedAtDesc(Long userId, Pageable pageable);
    long countByArticleId(Long articleId);
    long countByArticleIdAndViewedAtAfter(Long articleId, LocalDateTime time);
    List<BlogArticleView> findByArticleIdAndIpAndViewedAtAfter(Long articleId, String ip, LocalDateTime time);
}
