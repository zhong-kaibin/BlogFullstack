package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogCommentRepository extends JpaRepository<BlogComment, Long> {

    Page<BlogComment> findByArticleIdAndStatusAndDeletedAtIsNull(Long articleId, Integer status, Pageable pageable);

    List<BlogComment> findByArticleIdAndDeletedAtIsNullOrderByCreatedAtAsc(Long articleId);

    List<BlogComment> findByParentIdAndDeletedAtIsNullOrderByCreatedAtAsc(Long parentId);

    List<BlogComment> findByRootIdAndDeletedAtIsNullOrderByCreatedAtAsc(Long rootId);

    Page<BlogComment> findByStatusAndDeletedAtIsNull(Integer status, Pageable pageable);

    long countByArticleIdAndDeletedAtIsNull(Long articleId);

    @Modifying
    @Query("UPDATE BlogComment c SET c.likeCount = c.likeCount + 1 WHERE c.id = :id")
    int incrementLikeCount(@Param("id") Long id);
}
