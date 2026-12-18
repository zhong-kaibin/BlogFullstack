package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogTagDTO;
import com.example.usermanagement.blog.entity.BlogTag;
import com.example.usermanagement.blog.repository.BlogTagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BlogTagService {

    @Autowired
    private BlogTagRepository tagRepository;

    public List<BlogTag> findAll() {
        return tagRepository.findAllByOrderByArticleCountDescIdAsc();
    }

    public List<BlogTag> findHotTags() {
        return tagRepository.findByArticleCountGreaterThanOrderByArticleCountDescIdAsc(0);
    }

    public Optional<BlogTag> findById(Long id) {
        return tagRepository.findById(id);
    }

    public BlogTag save(BlogTagDTO dto) {
        BlogTag tag = new BlogTag();
        tag.setName(dto.getName());
        tag.setSlug(dto.getSlug() != null && !dto.getSlug().isEmpty() ? dto.getSlug() : toSlug(dto.getName()));
        tag.setColor(dto.getColor() == null ? "" : dto.getColor());
        tag.setArticleCount(0);
        return tagRepository.save(tag);
    }

    public BlogTag update(Long id, BlogTagDTO dto) {
        BlogTag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("标签不存在: " + id));
        tag.setName(dto.getName());
        if (dto.getSlug() != null && !dto.getSlug().isEmpty()) {
            tag.setSlug(dto.getSlug());
        }
        tag.setColor(dto.getColor() == null ? "" : dto.getColor());
        return tagRepository.save(tag);
    }

    public void delete(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new RuntimeException("标签不存在: " + id);
        }
        tagRepository.deleteById(id);
    }

    private String toSlug(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase().replaceAll("\\s+", "-").replaceAll("[^\\p{L}\\p{N}-]", "");
    }
}
