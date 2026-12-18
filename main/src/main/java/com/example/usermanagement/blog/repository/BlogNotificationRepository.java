package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogNotificationRepository extends JpaRepository<BlogNotification, Long> {
    Page<BlogNotification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    long countByUserIdAndIsReadFalse(Long userId);
    long countByUserIdAndIsReadTrue(Long userId);

    @Modifying
    @Query("UPDATE BlogNotification n SET n.isRead = true WHERE n.userId = :userId AND n.isRead = false")
    int markAllRead(@Param("userId") Long userId);
}
