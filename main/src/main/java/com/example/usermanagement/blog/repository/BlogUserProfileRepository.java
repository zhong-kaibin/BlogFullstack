package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogUserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogUserProfileRepository extends JpaRepository<BlogUserProfile, Long> {
}
