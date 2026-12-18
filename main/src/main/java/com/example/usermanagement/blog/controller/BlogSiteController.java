package com.example.usermanagement.blog.controller;

import com.example.usermanagement.blog.dto.BlogFriendLinkDTO;
import com.example.usermanagement.blog.dto.BlogSettingDTO;
import com.example.usermanagement.blog.entity.BlogArticleCollect;
import com.example.usermanagement.blog.entity.BlogArticleLike;
import com.example.usermanagement.blog.entity.BlogArticleView;
import com.example.usermanagement.blog.entity.BlogFriendLink;
import com.example.usermanagement.blog.entity.BlogNotification;
import com.example.usermanagement.blog.entity.BlogSetting;
import com.example.usermanagement.blog.service.BlogFriendLinkService;
import com.example.usermanagement.blog.service.BlogInteractionService;
import com.example.usermanagement.blog.service.BlogNotificationService;
import com.example.usermanagement.blog.service.BlogSettingService;
import com.example.usermanagement.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blog")
@CrossOrigin(origins = "*")
public class BlogSiteController {

    @Autowired
    private BlogFriendLinkService friendLinkService;
    @Autowired
    private BlogSettingService settingService;
    @Autowired
    private BlogNotificationService notificationService;
    @Autowired
    private BlogInteractionService interactionService;

    // ==================== 友情链接 ====================

    @GetMapping("/friend-links")
    public ResponseEntity<ApiResponse<List<BlogFriendLink>>> listFriendLinks(
            @RequestParam(required = false) Boolean enabledOnly) {
        return ResponseEntity.ok(ApiResponse.success(
                Boolean.TRUE.equals(enabledOnly) ? friendLinkService.findEnabled() : friendLinkService.findAll()));
    }

    @PostMapping("/friend-links")
    public ResponseEntity<ApiResponse<BlogFriendLink>> createFriendLink(@Valid @RequestBody BlogFriendLinkDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("创建成功", friendLinkService.save(dto)));
    }

    @PutMapping("/friend-links/{id}")
    public ResponseEntity<ApiResponse<BlogFriendLink>> updateFriendLink(@PathVariable Long id,
                                                                       @Valid @RequestBody BlogFriendLinkDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("更新成功", friendLinkService.update(id, dto)));
    }

    @DeleteMapping("/friend-links/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFriendLink(@PathVariable Long id) {
        friendLinkService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    // ==================== 站点配置 ====================

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSettings() {
        return ResponseEntity.ok(ApiResponse.success(settingService.getAllAsMap()));
    }

    @GetMapping("/settings/list")
    public ResponseEntity<ApiResponse<List<BlogSetting>>> listSettings() {
        return ResponseEntity.ok(ApiResponse.success(settingService.findAll()));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<BlogSetting>> saveSetting(@RequestBody BlogSettingDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("保存成功", settingService.save(dto)));
    }

    @DeleteMapping("/settings/{key}")
    public ResponseEntity<ApiResponse<Void>> deleteSetting(@PathVariable String key) {
        settingService.delete(key);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    // ==================== 通知 ====================

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<List<BlogNotification>>> myNotifications(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationService.findMine(userId, PageRequest.of(page, Math.min(size, 100))).getContent()));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@RequestParam Long userId) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.countUnread(userId)));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(@PathVariable Long id, @RequestParam Long userId) {
        notificationService.markRead(id, userId);
        return ResponseEntity.ok(ApiResponse.success("已读", null));
    }

    @PutMapping("/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead(@RequestParam Long userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(ApiResponse.success("全部已读", null));
    }

    // ==================== 个人互动列表 ====================

    @GetMapping("/users/{userId}/likes")
    public ResponseEntity<ApiResponse<List<BlogArticleLike>>> myLikes(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                interactionService.findLikedByUser(userId, PageRequest.of(page, Math.min(size, 100))).getContent()));
    }

    @GetMapping("/users/{userId}/collects")
    public ResponseEntity<ApiResponse<List<BlogArticleCollect>>> myCollects(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                interactionService.findCollectedByUser(userId, PageRequest.of(page, Math.min(size, 100))).getContent()));
    }

    @GetMapping("/users/{userId}/views")
    public ResponseEntity<ApiResponse<List<BlogArticleView>>> myViews(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                interactionService.findViewedByUser(userId, PageRequest.of(page, Math.min(size, 100))).getContent()));
    }
}

