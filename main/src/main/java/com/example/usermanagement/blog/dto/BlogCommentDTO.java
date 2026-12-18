package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class BlogCommentDTO {
    private Long articleId;

    private Long userId;

    private Long parentId = 0L;

    private Long replyToUserId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 2000, message = "评论内容不能超过2000字")
    private String content;

    private String ip = "";

    private String userAgent = "";

    private Integer status;
}
