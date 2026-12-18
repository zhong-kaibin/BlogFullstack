package com.example.usermanagement.blog.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlogCommentVO {
    private Long id;
    private Long articleId;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private String replyToUserName;
    private String content;
    private Integer status;
    private Integer likeCount;
    private LocalDateTime createdAt;
    private List<BlogCommentVO> children;
}
