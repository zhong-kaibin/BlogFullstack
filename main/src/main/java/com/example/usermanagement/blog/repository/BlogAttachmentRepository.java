package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogAttachment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogAttachmentRepository extends JpaRepository<BlogAttachment, Long> {
    Page<BlogAttachment> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<BlogAttachment> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
