package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogArticleRepository extends JpaRepository<BlogArticle, Long> {

    Optional<BlogArticle> findBySlugAndDeletedAtIsNull(String slug);

    Optional<BlogArticle> findByIdAndDeletedAtIsNull(Long id);

    boolean existsBySlug(String slug);

    Page<BlogArticle> findByDeletedAtIsNull(Pageable pageable);

    Page<BlogArticle> findByStatusAndDeletedAtIsNull(Integer status, Pageable pageable);

    Page<BlogArticle> findByAuthorIdAndDeletedAtIsNull(Long authorId, Pageable pageable);

    Page<BlogArticle> findByCategoryIdAndDeletedAtIsNull(Long categoryId, Pageable pageable);

    Page<BlogArticle> findBySeriesIdAndDeletedAtIsNull(Long seriesId, Pageable pageable);

    List<BlogArticle> findByAuthorIdAndDeletedAtIsNullOrderByCreatedAtDesc(Long authorId);

    long countByAuthorIdAndDeletedAtIsNull(Long authorId);

    @Query("SELECT a FROM BlogArticle a WHERE a.deletedAt IS NULL " +
            "AND (:status IS NULL OR a.status = :status) " +
            "AND (:categoryId IS NULL OR a.categoryId = :categoryId) " +
            "AND (:authorId IS NULL OR a.authorId = :authorId) " +
            "AND (:keyword IS NULL OR a.title LIKE %:keyword% OR a.summary LIKE %:keyword%)")
    Page<BlogArticle> search(@Param("status") Integer status,
                             @Param("categoryId") Long categoryId,
                             @Param("authorId") Long authorId,
                             @Param("keyword") String keyword,
                             Pageable pageable);

    @Query("SELECT a FROM BlogArticle a WHERE a.status = 1 AND a.deletedAt IS NULL " +
            "ORDER BY a.isTop DESC, a.publishTime DESC")
    Page<BlogArticle> findPublished(Pageable pageable);

    @Modifying
    @Query("UPDATE BlogArticle a SET a.viewCount = a.viewCount + 1 WHERE a.id = :id")
    int incrementViewCount(@Param("id") Long id);
}

