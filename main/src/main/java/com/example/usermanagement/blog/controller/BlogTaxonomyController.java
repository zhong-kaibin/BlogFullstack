package com.example.usermanagement.blog.controller;

import com.example.usermanagement.blog.dto.BlogCategoryDTO;
import com.example.usermanagement.blog.dto.BlogSeriesDTO;
import com.example.usermanagement.blog.dto.BlogTagDTO;
import com.example.usermanagement.blog.entity.BlogCategory;
import com.example.usermanagement.blog.entity.BlogSeries;
import com.example.usermanagement.blog.entity.BlogTag;
import com.example.usermanagement.blog.service.BlogCategoryService;
import com.example.usermanagement.blog.service.BlogSeriesService;
import com.example.usermanagement.blog.service.BlogTagService;
import com.example.usermanagement.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/blog")
@CrossOrigin(origins = "*")
public class BlogTaxonomyController {

    @Autowired
    private BlogCategoryService categoryService;
    @Autowired
    private BlogTagService tagService;
    @Autowired
    private BlogSeriesService seriesService;

    // ==================== 分类 ====================

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<BlogCategory>>> listCategories(
            @RequestParam(required = false) Boolean enabledOnly) {
        return ResponseEntity.ok(ApiResponse.success(
                Boolean.TRUE.equals(enabledOnly) ? categoryService.findEnabled() : categoryService.findAll()));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<BlogCategory>> getCategory(@PathVariable Long id) {
        return categoryService.findById(id)
                .map(c -> ResponseEntity.ok(ApiResponse.success(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<BlogCategory>> createCategory(@Valid @RequestBody BlogCategoryDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("创建成功", categoryService.save(dto)));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<BlogCategory>> updateCategory(@PathVariable Long id,
                                                                    @Valid @RequestBody BlogCategoryDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("更新成功", categoryService.update(id, dto)));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    // ==================== 标签 ====================

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<BlogTag>>> listTags(
            @RequestParam(required = false) Boolean hotOnly) {
        return ResponseEntity.ok(ApiResponse.success(
                Boolean.TRUE.equals(hotOnly) ? tagService.findHotTags() : tagService.findAll()));
    }

    @PostMapping("/tags")
    public ResponseEntity<ApiResponse<BlogTag>> createTag(@Valid @RequestBody BlogTagDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("创建成功", tagService.save(dto)));
    }

    @PutMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<BlogTag>> updateTag(@PathVariable Long id,
                                                          @Valid @RequestBody BlogTagDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("更新成功", tagService.update(id, dto)));
    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable Long id) {
        tagService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }

    // ==================== 专栏 ====================

    @GetMapping("/series")
    public ResponseEntity<ApiResponse<List<BlogSeries>>> listSeries(
            @RequestParam(required = false) Long authorId) {
        return ResponseEntity.ok(ApiResponse.success(
                authorId != null ? seriesService.findByAuthor(authorId) : seriesService.findAll()));
    }

    @GetMapping("/series/{id}")
    public ResponseEntity<ApiResponse<BlogSeries>> getSeries(@PathVariable Long id) {
        return seriesService.findById(id)
                .map(s -> ResponseEntity.ok(ApiResponse.success(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/series")
    public ResponseEntity<ApiResponse<BlogSeries>> createSeries(@Valid @RequestBody BlogSeriesDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("创建成功", seriesService.save(dto)));
    }

    @PutMapping("/series/{id}")
    public ResponseEntity<ApiResponse<BlogSeries>> updateSeries(@PathVariable Long id,
                                                                @Valid @RequestBody BlogSeriesDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("更新成功", seriesService.update(id, dto)));
    }

    @DeleteMapping("/series/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSeries(@PathVariable Long id) {
        seriesService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
