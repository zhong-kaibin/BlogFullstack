package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlogArticleDTO {

    private Long id;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不能超过200字")
    private String title;

    private String slug;

    @Size(max = 500, message = "摘要不能超过500字")
    private String summary;

    @NotBlank(message = "正文不能为空")
    private String content;

    private String contentFormat = "markdown";

    private String coverImage = "";

    private Long categoryId;

    private Long seriesId;

    private Long authorId;

    private Integer status = 0;

    private Boolean isTop = false;

    private Boolean isFeatured = false;

    private Boolean allowComment = true;

    private Integer readingTime = 0;

    private LocalDateTime publishTime;

    private List<Long> tagIds;
}
