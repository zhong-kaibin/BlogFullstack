package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogArticleVersionRepository extends JpaRepository<BlogArticleVersion, Long> {
    List<BlogArticleVersion> findByArticleIdOrderByVersionNoDesc(Long articleId);
    void deleteByArticleId(Long articleId);
}
