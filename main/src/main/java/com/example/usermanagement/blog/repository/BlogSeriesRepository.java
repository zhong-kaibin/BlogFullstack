package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogSeries;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogSeriesRepository extends JpaRepository<BlogSeries, Long> {
    Optional<BlogSeries> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<BlogSeries> findByAuthorIdOrderBySortOrderAscIdAsc(Long authorId);
    List<BlogSeries> findByStatusOrderBySortOrderAscIdAsc(Integer status);
}
