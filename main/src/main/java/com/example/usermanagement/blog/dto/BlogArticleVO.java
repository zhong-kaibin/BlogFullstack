package com.example.usermanagement.blog.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BlogArticleVO {
    private Long id;
    private String title;
    private String slug;
    private String summary;
    private String content;
    private String contentFormat;
    private String coverImage;
    private Long categoryId;
    private String categoryName;
    private Long seriesId;
    private String seriesName;
    private Long authorId;
    private String authorName;
    private Integer status;
    private Boolean isTop;
    private Boolean isFeatured;
    private Boolean allowComment;
    private Integer viewCount;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer readingTime;
    private LocalDateTime publishTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
