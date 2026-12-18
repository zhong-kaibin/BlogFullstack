package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogUserFollow;
import com.example.usermanagement.blog.entity.BlogUserFollowId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogUserFollowRepository extends JpaRepository<BlogUserFollow, BlogUserFollowId> {
    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);
    List<BlogUserFollow> findByFollowerId(Long followerId);
    List<BlogUserFollow> findByFollowingId(Long followingId);
    long countByFollowerId(Long followerId);
    long countByFollowingId(Long followingId);
    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
}
