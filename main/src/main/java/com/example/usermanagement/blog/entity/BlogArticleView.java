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
@Table(name = "blog_article_view", indexes = {
        @Index(name = "idx_view_article_time", columnList = "article_id, viewed_at"),
        @Index(name = "idx_view_user_time", columnList = "user_id, viewed_at")
})
public class BlogArticleView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "article_id", nullable = false)
    private Long articleId;

    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, length = 45)
    private String ip = "";

    @Column(name = "user_agent", nullable = false, length = 500)
    private String userAgent = "";

    @Column(name = "viewed_at", nullable = false, updatable = false)
    private LocalDateTime viewedAt;

    @PrePersist
    protected void onCreate() {
        viewedAt = LocalDateTime.now();
    }
}
