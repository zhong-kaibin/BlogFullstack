package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.entity.BlogNotification;
import com.example.usermanagement.blog.repository.BlogNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BlogNotificationService {

    @Autowired
    private BlogNotificationRepository notificationRepository;

    public void send(Long userId, Long senderId, String type, String title, String content, String link, Long articleId) {
        if (userId == null || userId.equals(senderId)) {
            return;
        }
        BlogNotification n = new BlogNotification();
        n.setUserId(userId);
        n.setSenderId(senderId);
        n.setType(type);
        n.setTitle(title == null ? "" : title);
        n.setContent(content == null ? "" : content);
        n.setLink(link == null ? "" : link);
        n.setArticleId(articleId);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    public Page<BlogNotification> findMine(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public void markRead(Long id, Long userId) {
        BlogNotification n = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知不存在: " + id));
        if (!n.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作该通知");
        }
        n.setIsRead(true);
        notificationRepository.save(n);
    }

    public void markAllRead(Long userId) {
        notificationRepository.markAllRead(userId);
    }
}
