package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogCategoryRepository extends JpaRepository<BlogCategory, Long> {
    Optional<BlogCategory> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<BlogCategory> findByStatusOrderBySortOrderAscIdAsc(Integer status);
    List<BlogCategory> findByParentIdOrderBySortOrderAscIdAsc(Long parentId);
}
