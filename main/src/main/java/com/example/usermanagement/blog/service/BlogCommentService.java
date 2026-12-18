package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogCommentDTO;
import com.example.usermanagement.blog.dto.BlogCommentVO;
import com.example.usermanagement.blog.entity.BlogArticle;
import com.example.usermanagement.blog.entity.BlogComment;
import com.example.usermanagement.blog.repository.BlogArticleRepository;
import com.example.usermanagement.blog.repository.BlogCommentRepository;
import com.example.usermanagement.blog.repository.BlogUserProfileRepository;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class BlogCommentService {

    @Autowired
    private BlogCommentRepository commentRepository;
    @Autowired
    private BlogArticleRepository articleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BlogUserProfileRepository profileRepository;

    public Page<BlogComment> findApprovedByArticle(Long articleId, Pageable pageable) {
        return commentRepository.findByArticleIdAndStatusAndDeletedAtIsNull(articleId, 1, pageable);
    }

    public Page<BlogComment> findByStatus(Integer status, Pageable pageable) {
        return commentRepository.findByStatusAndDeletedAtIsNull(status, pageable);
    }

    public List<BlogCommentVO> buildTree(Long articleId) {
        List<BlogComment> comments = commentRepository
                .findByArticleIdAndDeletedAtIsNullOrderByCreatedAtAsc(articleId);
        Map<Long, BlogCommentVO> map = new LinkedHashMap<>();
        for (BlogComment c : comments) {
            map.put(c.getId(), toVO(c));
        }
        List<BlogCommentVO> roots = new ArrayList<>();
        for (BlogCommentVO vo : map.values()) {
            if (vo.getParentId() == null || vo.getParentId() == 0L) {
                roots.add(vo);
            } else {
                BlogCommentVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) parent.setChildren(new ArrayList<>());
                    parent.getChildren().add(vo);
                } else {
                    roots.add(vo);
                }
            }
        }
        return roots;
    }

    public BlogComment add(BlogCommentDTO dto) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(dto.getArticleId())
                .orElseThrow(() -> new RuntimeException("文章不存在: " + dto.getArticleId()));
        if (!Boolean.TRUE.equals(article.getAllowComment())) {
            throw new RuntimeException("该文章已关闭评论");
        }
        BlogComment comment = new BlogComment();
        comment.setArticleId(dto.getArticleId());
        comment.setUserId(dto.getUserId());
        comment.setContent(dto.getContent());
        comment.setIp(dto.getIp() == null ? "" : dto.getIp());
        comment.setUserAgent(dto.getUserAgent() == null ? "" : dto.getUserAgent());
        comment.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        if (dto.getParentId() == null || dto.getParentId() == 0L) {
            comment.setParentId(0L);
            comment.setRootId(0L);
        } else {
            BlogComment parent = commentRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("回复的评论不存在: " + dto.getParentId()));
            comment.setParentId(parent.getId());
            comment.setRootId(parent.getRootId() == null || parent.getRootId() == 0L ? parent.getId() : parent.getRootId());
            comment.setReplyToUserId(dto.getReplyToUserId() != null ? dto.getReplyToUserId() : parent.getUserId());
        }
        comment = commentRepository.save(comment);
        if (comment.getRootId() == 0L) {
            comment.setRootId(comment.getId());
            comment = commentRepository.save(comment);
        }
        if (comment.getStatus() == 1) {
            article.setCommentCount(article.getCommentCount() + 1);
            articleRepository.save(article);
        }
        return comment;
    }

    public BlogComment audit(Long id, Integer status) {
        BlogComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在: " + id));
        int oldStatus = comment.getStatus() == null ? 0 : comment.getStatus();
        comment.setStatus(status);
        comment = commentRepository.save(comment);
        if (oldStatus != status) {
            BlogArticle article = articleRepository.findById(comment.getArticleId()).orElse(null);
            if (article != null) {
                if (status == 1) {
                    article.setCommentCount(article.getCommentCount() + 1);
                } else if (oldStatus == 1 && article.getCommentCount() > 0) {
                    article.setCommentCount(article.getCommentCount() - 1);
                }
                articleRepository.save(article);
            }
        }
        return comment;
    }

    public void softDelete(Long id) {
        BlogComment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在: " + id));
        comment.setDeletedAt(LocalDateTime.now());
        commentRepository.save(comment);
        if (comment.getStatus() != null && comment.getStatus() == 1) {
            articleRepository.findById(comment.getArticleId()).ifPresent(article -> {
                article.setCommentCount(Math.max(0, article.getCommentCount() - 1));
                articleRepository.save(article);
            });
        }
    }

    public BlogCommentVO toVO(BlogComment c) {
        BlogCommentVO vo = new BlogCommentVO();
        vo.setId(c.getId());
        vo.setArticleId(c.getArticleId());
        vo.setUserId(c.getUserId());
        if (c.getUserId() != null) {
            Optional<User> u = userRepository.findById(c.getUserId());
            if (u.isPresent()) {
                User user = u.get();
                vo.setUserName(user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
                profileRepository.findById(user.getId()).ifPresent(p -> vo.setUserAvatar(p.getAvatar()));
            }
        }
        vo.setParentId(c.getParentId());
        vo.setRootId(c.getRootId());
        vo.setReplyToUserId(c.getReplyToUserId());
        if (c.getReplyToUserId() != null) {
            userRepository.findById(c.getReplyToUserId()).ifPresent(u ->
                    vo.setReplyToUserName(u.getNickname() != null && !u.getNickname().isEmpty() ? u.getNickname() : u.getUsername()));
        }
        vo.setContent(c.getContent());
        vo.setStatus(c.getStatus());
        vo.setLikeCount(c.getLikeCount());
        vo.setCreatedAt(c.getCreatedAt());
        return vo;
    }
}

