package com.example.usermanagement.blog.controller;

import com.example.usermanagement.blog.dto.BlogCommentDTO;
import com.example.usermanagement.blog.dto.BlogCommentVO;
import com.example.usermanagement.blog.entity.BlogComment;
import com.example.usermanagement.blog.service.BlogCommentService;
import com.example.usermanagement.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/blog/comments")
@CrossOrigin(origins = "*")
public class BlogCommentController {

    @Autowired
    private BlogCommentService commentService;

    /** 获取某篇文章的评论树（仅已审核通过） */
    @GetMapping("/article/{articleId}")
    public ResponseEntity<ApiResponse<List<BlogCommentVO>>> listByArticle(@PathVariable Long articleId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.buildTree(articleId)));
    }

    /** 后台：按状态分页查询评论 */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BlogComment>>> listByStatus(
            @RequestParam(defaultValue = "0") Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                commentService.findByStatus(status, org.springframework.data.domain.PageRequest.of(page, Math.min(size, 100)))
                        .getContent()));
    }

    /** 发表评论 */
    @PostMapping
    public ResponseEntity<ApiResponse<BlogComment>> add(@Valid @RequestBody BlogCommentDTO dto,
                                                        HttpServletRequest request) {
        if (dto.getIp() == null || dto.getIp().isEmpty()) {
            dto.setIp(clientIp(request));
        }
        if (dto.getUserAgent() == null || dto.getUserAgent().isEmpty()) {
            dto.setUserAgent(request.getHeader("User-Agent"));
        }
        return ResponseEntity.ok(ApiResponse.success("评论成功", commentService.add(dto)));
    }

    /** 后台：审核评论 */
    @PutMapping("/{id}/audit")
    public ResponseEntity<ApiResponse<BlogComment>> audit(@PathVariable Long id,
                                                          @RequestParam Integer status) {
        return ResponseEntity.ok(ApiResponse.success("审核完成", commentService.audit(id, status)));
    }

    /** 删除评论（软删除） */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        commentService.softDelete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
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
