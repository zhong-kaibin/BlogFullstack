package com.example.usermanagement.blog.controller;

import com.example.usermanagement.blog.entity.BlogArticleVersion;
import com.example.usermanagement.blog.repository.BlogArticleVersionRepository;
import com.example.usermanagement.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blog")
@CrossOrigin(origins = "*")
public class BlogVersionController {

    @Autowired
    private BlogArticleVersionRepository versionRepository;

    @GetMapping("/articles/{articleId}/versions")
    public ResponseEntity<ApiResponse<List<BlogArticleVersion>>> versions(@PathVariable Long articleId) {
        return ResponseEntity.ok(ApiResponse.success(
                versionRepository.findByArticleIdOrderByVersionNoDesc(articleId)));
    }
}
