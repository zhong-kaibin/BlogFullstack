package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.entity.BlogArticle;
import com.example.usermanagement.blog.entity.BlogArticleCollect;
import com.example.usermanagement.blog.entity.BlogArticleLike;
import com.example.usermanagement.blog.entity.BlogArticleView;
import com.example.usermanagement.blog.repository.BlogArticleCollectRepository;
import com.example.usermanagement.blog.repository.BlogArticleLikeRepository;
import com.example.usermanagement.blog.repository.BlogArticleRepository;
import com.example.usermanagement.blog.repository.BlogArticleViewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BlogInteractionService {

    @Autowired
    private BlogArticleRepository articleRepository;
    @Autowired
    private BlogArticleLikeRepository likeRepository;
    @Autowired
    private BlogArticleCollectRepository collectRepository;
    @Autowired
    private BlogArticleViewRepository viewRepository;

    public boolean toggleLike(Long articleId, Long userId) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + articleId));
        var existing = likeRepository.findByArticleIdAndUserId(articleId, userId);
        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            article.setLikeCount(Math.max(0, article.getLikeCount() - 1));
            articleRepository.save(article);
            return false;
        }
        BlogArticleLike like = new BlogArticleLike();
        like.setArticleId(articleId);
        like.setUserId(userId);
        likeRepository.save(like);
        article.setLikeCount(article.getLikeCount() + 1);
        articleRepository.save(article);
        return true;
    }

    public boolean toggleCollect(Long articleId, Long userId) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + articleId));
        var existing = collectRepository.findByArticleIdAndUserId(articleId, userId);
        if (existing.isPresent()) {
            collectRepository.delete(existing.get());
            article.setCollectCount(Math.max(0, article.getCollectCount() - 1));
            articleRepository.save(article);
            return false;
        }
        BlogArticleCollect collect = new BlogArticleCollect();
        collect.setArticleId(articleId);
        collect.setUserId(userId);
        collectRepository.save(collect);
        article.setCollectCount(article.getCollectCount() + 1);
        articleRepository.save(article);
        return true;
    }

    public void recordView(Long articleId, Long userId, String ip, String userAgent) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + articleId));
        LocalDateTime before = LocalDateTime.now().minusMinutes(30);
        if (ip != null && !ip.isEmpty()) {
            List<BlogArticleView> recent = viewRepository
                    .findByArticleIdAndIpAndViewedAtAfter(articleId, ip, before);
            if (!recent.isEmpty()) {
                return;
            }
        }
        BlogArticleView view = new BlogArticleView();
        view.setArticleId(articleId);
        view.setUserId(userId);
        view.setIp(ip == null ? "" : ip);
        view.setUserAgent(userAgent == null ? "" : userAgent);
        viewRepository.save(view);
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
    }

    public Page<BlogArticleLike> findLikedByUser(Long userId, Pageable pageable) {
        return likeRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Page<BlogArticleCollect> findCollectedByUser(Long userId, Pageable pageable) {
        return collectRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Page<BlogArticleView> findViewedByUser(Long userId, Pageable pageable) {
        return viewRepository.findByUserIdOrderByViewedAtDesc(userId, pageable);
    }
}
