package com.example.usermanagement.blog.controller;

import com.example.usermanagement.blog.dto.BlogArticleDTO;
import com.example.usermanagement.blog.dto.BlogArticleVO;
import com.example.usermanagement.blog.entity.BlogArticle;
import com.example.usermanagement.blog.entity.BlogTag;
import com.example.usermanagement.blog.service.BlogArticleService;
import com.example.usermanagement.blog.service.BlogInteractionService;
import com.example.usermanagement.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/blog/articles")
@CrossOrigin(origins = "*")
public class BlogArticleController {

    @Autowired
    private BlogArticleService articleService;
    @Autowired
    private BlogInteractionService interactionService;

    /** 前台：已发布文章分页列表 */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BlogArticleVO>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String keyword) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "publishTime"));
        Page<BlogArticle> result;
        if (status == null && categoryId == null && authorId == null && keyword == null) {
            result = articleService.findPublished(pageable);
        } else {
            // 列表默认只展示已发布，除非显式传 status
            if (status == null) status = 1;
            result = articleService.search(status, categoryId, authorId, keyword, pageable);
        }
        return ResponseEntity.ok(ApiResponse.success(toPageVO(result, false)));
    }

    /** 后台：全部文章分页查询 */
    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<Page<BlogArticleVO>>> adminList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String keyword) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<BlogArticle> result = articleService.search(status, categoryId, authorId, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(toPageVO(result, false)));
    }

    /** 根据 slug 获取文章详情（前台） */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBySlug(@PathVariable String slug, HttpServletRequest request) {
        return articleService.findBySlug(slug)
                .map(article -> {
                    interactionService.recordView(article.getId(), null, clientIp(request), request.getHeader("User-Agent"));
                    return ResponseEntity.ok(ApiResponse.success(buildDetail(article)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** 根据 ID 获取文章详情 */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable Long id, HttpServletRequest request) {
        return articleService.findById(id)
                .map(article -> {
                    interactionService.recordView(article.getId(), null, clientIp(request), request.getHeader("User-Agent"));
                    return ResponseEntity.ok(ApiResponse.success(buildDetail(article)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    /** 后台：按 ID 获取文章（不做浏览计数） */
    @GetMapping("/admin/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adminGetById(@PathVariable Long id) {
        return articleService.findById(id)
                .map(article -> ResponseEntity.ok(ApiResponse.success(buildDetail(article))))
                .orElse(ResponseEntity.notFound().build());
    }

    /** 创建文章 */
    @PostMapping
    public ResponseEntity<ApiResponse<BlogArticleVO>> create(@Valid @RequestBody BlogArticleDTO dto) {
        if (dto.getSlug() != null && !dto.getSlug().isEmpty()
                && articleService.findBySlug(dto.getSlug()).isPresent()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("slug 已存在"));
        }
        BlogArticle article = articleService.save(dto);
        BlogArticleVO vo = articleService.toVO(article);
        vo.setContent(null);
        return ResponseEntity.ok(ApiResponse.success("创建成功", vo));
    }

    /** 更新文章 */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BlogArticleVO>> update(@PathVariable Long id,
                                                             @Valid @RequestBody BlogArticleDTO dto) {
        BlogArticle article = articleService.update(id, dto);
        BlogArticleVO vo = articleService.toVO(article);
        vo.setContent(null);
        return ResponseEntity.ok(ApiResponse.success("更新成功", vo));
    }

    /** 发布文章 */
    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<Void>> publish(@PathVariable Long id) {
        articleService.publish(id);
        return ResponseEntity.ok(ApiResponse.success("发布成功", null));
    }

    /** 软删除文章 */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        articleService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    /** 彻底删除 */
    @DeleteMapping("/{id}/hard")
    public ResponseEntity<ApiResponse<Void>> hardDelete(@PathVariable Long id) {
        articleService.hardDelete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    /** 文章标签 */
    @GetMapping("/{id}/tags")
    public ResponseEntity<ApiResponse<List<BlogTag>>> tags(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getArticleTags(id)));
    }

    /** 点赞（返回当前状态） */
    @PostMapping("/{id}/like")
    public ResponseEntity<ApiResponse<Boolean>> like(@PathVariable Long id,
                                                     @RequestParam Long userId) {
        return ResponseEntity.ok(ApiResponse.success(interactionService.toggleLike(id, userId)));
    }

    /** 收藏（返回当前状态） */
    @PostMapping("/{id}/collect")
    public ResponseEntity<ApiResponse<Boolean>> collect(@PathVariable Long id,
                                                        @RequestParam Long userId) {
        return ResponseEntity.ok(ApiResponse.success(interactionService.toggleCollect(id, userId)));
    }

    /** 浏览记录（手动触发） */
    @PostMapping("/{id}/view")
    public ResponseEntity<ApiResponse<Void>> view(@PathVariable Long id,
                                                  @RequestParam(required = false) Long userId,
                                                  HttpServletRequest request) {
        interactionService.recordView(id, userId, clientIp(request), request.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success("ok", null));
    }

    private Map<String, Object> buildDetail(BlogArticle article) {
        BlogArticleVO vo = articleService.toVO(article);
        Map<String, Object> result = new HashMap<>();
        result.put("article", vo);
        result.put("tags", articleService.getArticleTags(article.getId()));
        return result;
    }

    private Page<BlogArticleVO> toPageVO(Page<BlogArticle> page, boolean withContent) {
        return new PageImpl<>(
                page.getContent().stream().map(a -> {
                    BlogArticleVO vo = articleService.toVO(a);
                    if (!withContent) vo.setContent(null);
                    return vo;
                }).collect(Collectors.toList()),
                page.getPageable(),
                page.getTotalElements());
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
