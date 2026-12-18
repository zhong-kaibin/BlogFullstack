package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogArticleDTO;
import com.example.usermanagement.blog.dto.BlogArticleVO;
import com.example.usermanagement.blog.entity.BlogArticle;
import com.example.usermanagement.blog.entity.BlogArticleTag;
import com.example.usermanagement.blog.entity.BlogArticleVersion;
import com.example.usermanagement.blog.entity.BlogCategory;
import com.example.usermanagement.blog.entity.BlogSeries;
import com.example.usermanagement.blog.entity.BlogTag;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.blog.repository.BlogArticleRepository;
import com.example.usermanagement.blog.repository.BlogArticleTagRepository;
import com.example.usermanagement.blog.repository.BlogArticleVersionRepository;
import com.example.usermanagement.blog.repository.BlogCategoryRepository;
import com.example.usermanagement.blog.repository.BlogSeriesRepository;
import com.example.usermanagement.blog.repository.BlogTagRepository;
import com.example.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BlogArticleService {

    @Autowired
    private BlogArticleRepository articleRepository;
    @Autowired
    private BlogArticleTagRepository articleTagRepository;
    @Autowired
    private BlogArticleVersionRepository articleVersionRepository;
    @Autowired
    private BlogTagRepository tagRepository;
    @Autowired
    private BlogCategoryRepository categoryRepository;
    @Autowired
    private BlogSeriesRepository seriesRepository;
    @Autowired
    private UserRepository userRepository;

    public Page<BlogArticle> findPublished(Pageable pageable) {
        return articleRepository.findPublished(pageable);
    }

    public Page<BlogArticle> search(Integer status, Long categoryId, Long authorId, String keyword, Pageable pageable) {
        return articleRepository.search(status, categoryId, authorId, keyword, pageable);
    }

    public Optional<BlogArticle> findById(Long id) {
        return articleRepository.findByIdAndDeletedAtIsNull(id);
    }

    public Optional<BlogArticle> findBySlug(String slug) {
        return articleRepository.findBySlugAndDeletedAtIsNull(slug);
    }

    public List<BlogArticle> findByAuthor(Long authorId) {
        return articleRepository.findByAuthorIdAndDeletedAtIsNullOrderByCreatedAtDesc(authorId);
    }

    public BlogArticle save(BlogArticleDTO dto) {
        BlogArticle article = new BlogArticle();
        article.setTitle(dto.getTitle());
        article.setSlug(dto.getSlug() != null && !dto.getSlug().isEmpty() ? dto.getSlug() : toSlug(dto.getTitle()));
        article.setSummary(dto.getSummary() == null ? "" : dto.getSummary());
        article.setContent(dto.getContent());
        article.setContentFormat(dto.getContentFormat() == null ? "markdown" : dto.getContentFormat());
        article.setCoverImage(dto.getCoverImage() == null ? "" : dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setSeriesId(dto.getSeriesId());
        article.setAuthorId(dto.getAuthorId());
        article.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        article.setIsTop(dto.getIsTop() != null && dto.getIsTop());
        article.setIsFeatured(dto.getIsFeatured() != null && dto.getIsFeatured());
        article.setAllowComment(dto.getAllowComment() == null || dto.getAllowComment());
        article.setReadingTime(dto.getReadingTime() == null ? 0 : dto.getReadingTime());
        if (article.getStatus() == 1 && dto.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        } else {
            article.setPublishTime(dto.getPublishTime());
        }
        article = articleRepository.save(article);
        syncTags(article.getId(), dto.getTagIds());
        return article;
    }

    public BlogArticle update(Long id, BlogArticleDTO dto) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + id));

        // 保存历史版本
        saveVersion(article);

        article.setTitle(dto.getTitle());
        if (dto.getSlug() != null && !dto.getSlug().isEmpty()) {
            article.setSlug(dto.getSlug());
        }
        article.setSummary(dto.getSummary() == null ? "" : dto.getSummary());
        article.setContent(dto.getContent());
        article.setContentFormat(dto.getContentFormat() == null ? "markdown" : dto.getContentFormat());
        article.setCoverImage(dto.getCoverImage() == null ? "" : dto.getCoverImage());
        article.setCategoryId(dto.getCategoryId());
        article.setSeriesId(dto.getSeriesId());
        if (dto.getAuthorId() != null) {
            article.setAuthorId(dto.getAuthorId());
        }
        if (dto.getStatus() != null) {
            if (dto.getStatus() == 1 && article.getStatus() != 1 && article.getPublishTime() == null) {
                article.setPublishTime(LocalDateTime.now());
            }
            article.setStatus(dto.getStatus());
        }
        article.setIsTop(dto.getIsTop() != null && dto.getIsTop());
        article.setIsFeatured(dto.getIsFeatured() != null && dto.getIsFeatured());
        article.setAllowComment(dto.getAllowComment() == null || dto.getAllowComment());
        article.setReadingTime(dto.getReadingTime() == null ? 0 : dto.getReadingTime());
        if (dto.getPublishTime() != null) {
            article.setPublishTime(dto.getPublishTime());
        }
        article = articleRepository.save(article);
        syncTags(article.getId(), dto.getTagIds());
        return article;
    }

    public void softDelete(Long id) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + id));
        article.setDeletedAt(LocalDateTime.now());
        articleRepository.save(article);
    }

    public void hardDelete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new RuntimeException("文章不存在: " + id);
        }
        articleTagRepository.deleteByArticleId(id);
        articleVersionRepository.deleteByArticleId(id);
        articleRepository.deleteById(id);
    }

    public void publish(Long id) {
        BlogArticle article = articleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("文章不存在: " + id));
        article.setStatus(1);
        if (article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        articleRepository.save(article);
    }

    public List<BlogTag> getArticleTags(Long articleId) {
        List<BlogArticleTag> relations = articleTagRepository.findByArticleId(articleId);
        List<Long> tagIds = relations.stream().map(BlogArticleTag::getTagId).collect(Collectors.toList());
        if (tagIds.isEmpty()) return new ArrayList<>();
        return tagRepository.findAllById(tagIds);
    }

    public void syncTags(Long articleId, List<Long> tagIds) {
        List<BlogArticleTag> existing = articleTagRepository.findByArticleId(articleId);
        Set<Long> oldIds = existing.stream().map(BlogArticleTag::getTagId).collect(Collectors.toSet());
        Set<Long> newIds = tagIds == null ? new HashSet<>() : tagIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());

        for (Long tagId : oldIds) {
            if (!newIds.contains(tagId)) {
                articleTagRepository.deleteByArticleIdAndTagId(articleId, tagId);
                tagRepository.findById(tagId).ifPresent(tag -> {
                    tag.setArticleCount(Math.max(0, tag.getArticleCount() - 1));
                    tagRepository.save(tag);
                });
            }
        }
        for (Long tagId : newIds) {
            if (!oldIds.contains(tagId)) {
                BlogArticleTag relation = new BlogArticleTag();
                relation.setArticleId(articleId);
                relation.setTagId(tagId);
                articleTagRepository.save(relation);
                tagRepository.findById(tagId).ifPresent(tag -> {
                    tag.setArticleCount(tag.getArticleCount() + 1);
                    tagRepository.save(tag);
                });
            }
        }
    }

    private void saveVersion(BlogArticle article) {
        List<BlogArticleVersion> versions = articleVersionRepository.findByArticleIdOrderByVersionNoDesc(article.getId());
        int nextVersion = versions.isEmpty() ? 1 : versions.get(0).getVersionNo() + 1;
        BlogArticleVersion version = new BlogArticleVersion();
        version.setArticleId(article.getId());
        version.setVersionNo(nextVersion);
        version.setTitle(article.getTitle());
        version.setContent(article.getContent());
        version.setEditorId(article.getAuthorId());
        articleVersionRepository.save(version);
    }

    public BlogArticleVO toVO(BlogArticle article) {
        BlogArticleVO vo = new BlogArticleVO();
        vo.setId(article.getId());
        vo.setTitle(article.getTitle());
        vo.setSlug(article.getSlug());
        vo.setSummary(article.getSummary());
        vo.setContent(article.getContent());
        vo.setContentFormat(article.getContentFormat());
        vo.setCoverImage(article.getCoverImage());
        vo.setCategoryId(article.getCategoryId());
        if (article.getCategoryId() != null) {
            categoryRepository.findById(article.getCategoryId()).map(BlogCategory::getName).ifPresent(vo::setCategoryName);
        }
        vo.setSeriesId(article.getSeriesId());
        if (article.getSeriesId() != null) {
            seriesRepository.findById(article.getSeriesId()).map(BlogSeries::getName).ifPresent(vo::setSeriesName);
        }
        vo.setAuthorId(article.getAuthorId());
        if (article.getAuthorId() != null) {
            Optional<User> author = userRepository.findById(article.getAuthorId());
            author.ifPresent(u -> vo.setAuthorName(u.getNickname() != null && !u.getNickname().isEmpty() ? u.getNickname() : u.getUsername()));
        }
        vo.setStatus(article.getStatus());
        vo.setIsTop(article.getIsTop());
        vo.setIsFeatured(article.getIsFeatured());
        vo.setAllowComment(article.getAllowComment());
        vo.setViewCount(article.getViewCount());
        vo.setLikeCount(article.getLikeCount());
        vo.setCollectCount(article.getCollectCount());
        vo.setCommentCount(article.getCommentCount());
        vo.setReadingTime(article.getReadingTime());
        vo.setPublishTime(article.getPublishTime());
        vo.setCreatedAt(article.getCreatedAt());
        vo.setUpdatedAt(article.getUpdatedAt());
        return vo;
    }

    private String toSlug(String title) {
        if (title == null) return "";
        return title.trim().toLowerCase().replaceAll("\\s+", "-").replaceAll("[^\\p{L}\\p{N}-]", "");
    }
}

