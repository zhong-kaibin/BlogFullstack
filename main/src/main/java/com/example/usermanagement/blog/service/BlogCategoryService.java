package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogCategoryDTO;
import com.example.usermanagement.blog.entity.BlogCategory;
import com.example.usermanagement.blog.repository.BlogCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BlogCategoryService {

    @Autowired
    private BlogCategoryRepository categoryRepository;

    public List<BlogCategory> findAll() {
        return categoryRepository.findAll();
    }

    public List<BlogCategory> findEnabled() {
        return categoryRepository.findByStatusOrderBySortOrderAscIdAsc(1);
    }

    public Optional<BlogCategory> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public BlogCategory save(BlogCategoryDTO dto) {
        BlogCategory category = new BlogCategory();
        category.setName(dto.getName());
        category.setSlug(dto.getSlug() != null && !dto.getSlug().isEmpty() ? dto.getSlug() : toSlug(dto.getName()));
        category.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        category.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        category.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return categoryRepository.save(category);
    }

    public BlogCategory update(Long id, BlogCategoryDTO dto) {
        BlogCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在: " + id));
        category.setName(dto.getName());
        if (dto.getSlug() != null && !dto.getSlug().isEmpty()) {
            category.setSlug(dto.getSlug());
        }
        category.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        category.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        category.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new RuntimeException("分类不存在: " + id);
        }
        categoryRepository.deleteById(id);
    }

    private String toSlug(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase().replaceAll("\\s+", "-").replaceAll("[^\\p{L}\\p{N}-]", "");
    }
}
