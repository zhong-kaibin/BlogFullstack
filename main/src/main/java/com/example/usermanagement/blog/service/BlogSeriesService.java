package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogSeriesDTO;
import com.example.usermanagement.blog.entity.BlogSeries;
import com.example.usermanagement.blog.repository.BlogSeriesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BlogSeriesService {

    @Autowired
    private BlogSeriesRepository seriesRepository;

    public List<BlogSeries> findAll() {
        return seriesRepository.findAll();
    }

    public List<BlogSeries> findByAuthor(Long authorId) {
        return seriesRepository.findByAuthorIdOrderBySortOrderAscIdAsc(authorId);
    }

    public Optional<BlogSeries> findById(Long id) {
        return seriesRepository.findById(id);
    }

    public BlogSeries save(BlogSeriesDTO dto) {
        BlogSeries series = new BlogSeries();
        series.setName(dto.getName());
        series.setSlug(dto.getSlug() != null && !dto.getSlug().isEmpty() ? dto.getSlug() : toSlug(dto.getName()));
        series.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        series.setCoverImage(dto.getCoverImage() == null ? "" : dto.getCoverImage());
        series.setAuthorId(dto.getAuthorId());
        series.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        series.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return seriesRepository.save(series);
    }

    public BlogSeries update(Long id, BlogSeriesDTO dto) {
        BlogSeries series = seriesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("专栏不存在: " + id));
        series.setName(dto.getName());
        if (dto.getSlug() != null && !dto.getSlug().isEmpty()) {
            series.setSlug(dto.getSlug());
        }
        series.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        series.setCoverImage(dto.getCoverImage() == null ? "" : dto.getCoverImage());
        if (dto.getAuthorId() != null) {
            series.setAuthorId(dto.getAuthorId());
        }
        series.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        series.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return seriesRepository.save(series);
    }

    public void delete(Long id) {
        if (!seriesRepository.existsById(id)) {
            throw new RuntimeException("专栏不存在: " + id);
        }
        seriesRepository.deleteById(id);
    }

    private String toSlug(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase().replaceAll("\\s+", "-").replaceAll("[^\\p{L}\\p{N}-]", "");
    }
}
