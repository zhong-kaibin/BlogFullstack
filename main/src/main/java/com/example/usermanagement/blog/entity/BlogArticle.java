package com.example.usermanagement.blog.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "blog_article", indexes = {
        @Index(name = "idx_article_author", columnList = "author_id"),
        @Index(name = "idx_article_category", columnList = "category_id"),
        @Index(name = "idx_article_series", columnList = "series_id"),
        @Index(name = "idx_article_status_publish", columnList = "status, publish_time"),
        @Index(name = "idx_article_deleted", columnList = "deleted_at")
})
public class BlogArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 200, unique = true)
    private String slug;

    @Column(nullable = false, length = 500)
    private String summary = "";

    @Lob
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "content_format", nullable = false, length = 20)
    private String contentFormat = "markdown";

    @Column(name = "cover_image", nullable = false, length = 500)
    private String coverImage = "";

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "series_id")
    private Long seriesId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    /** 0草稿 1已发布 2定时发布 3已归档 */
    @Column(nullable = false)
    private Integer status = 0;

    @Column(name = "is_top", nullable = false)
    private Boolean isTop = false;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "allow_comment", nullable = false)
    private Boolean allowComment = true;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;

    @Column(name = "collect_count", nullable = false)
    private Integer collectCount = 0;

    @Column(name = "comment_count", nullable = false)
    private Integer commentCount = 0;

    @Column(name = "reading_time", nullable = false)
    private Integer readingTime = 0;

    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
