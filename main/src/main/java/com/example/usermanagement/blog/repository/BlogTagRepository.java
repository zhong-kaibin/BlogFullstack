package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogTagRepository extends JpaRepository<BlogTag, Long> {
    Optional<BlogTag> findByName(String name);
    Optional<BlogTag> findBySlug(String slug);
    boolean existsByName(String name);
    boolean existsBySlug(String slug);
    List<BlogTag> findAllByOrderByArticleCountDescIdAsc();
    List<BlogTag> findByArticleCountGreaterThanOrderByArticleCountDescIdAsc(Integer count);
}
