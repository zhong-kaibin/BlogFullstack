package com.example.usermanagement.blog.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogUserFollowId implements Serializable {
    private Long followerId;
    private Long followingId;
}
