package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticleTag;
import com.example.usermanagement.blog.entity.BlogArticleTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogArticleTagRepository extends JpaRepository<BlogArticleTag, BlogArticleTagId> {
    List<BlogArticleTag> findByArticleId(Long articleId);
    List<BlogArticleTag> findByTagId(Long tagId);
    void deleteByArticleId(Long articleId);
    void deleteByArticleIdAndTagId(Long articleId, Long tagId);
    void deleteByTagId(Long tagId);
    boolean existsByArticleIdAndTagId(Long articleId, Long tagId);
}

