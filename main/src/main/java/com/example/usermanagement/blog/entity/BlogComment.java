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
@Table(name = "blog_comment", indexes = {
        @Index(name = "idx_comment_article", columnList = "article_id, status, created_at"),
        @Index(name = "idx_comment_parent", columnList = "parent_id"),
        @Index(name = "idx_comment_root", columnList = "root_id"),
        @Index(name = "idx_comment_user", columnList = "user_id")
})
public class BlogComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "article_id", nullable = false)
    private Long articleId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "parent_id", nullable = false)
    private Long parentId = 0L;

    @Column(name = "root_id", nullable = false)
    private Long rootId = 0L;

    @Column(name = "reply_to_user_id")
    private Long replyToUserId;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /** 0待审核 1已通过 2已拒绝 3垃圾 */
    @Column(nullable = false)
    private Integer status = 0;

    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;

    @Column(nullable = false, length = 45)
    private String ip = "";

    @Column(name = "user_agent", nullable = false, length = 500)
    private String userAgent = "";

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
