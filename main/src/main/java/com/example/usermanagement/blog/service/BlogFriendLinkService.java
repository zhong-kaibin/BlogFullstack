package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogFriendLinkDTO;
import com.example.usermanagement.blog.entity.BlogFriendLink;
import com.example.usermanagement.blog.repository.BlogFriendLinkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BlogFriendLinkService {

    @Autowired
    private BlogFriendLinkRepository friendLinkRepository;

    public List<BlogFriendLink> findEnabled() {
        return friendLinkRepository.findByStatusOrderBySortOrderAscIdAsc(1);
    }

    public List<BlogFriendLink> findAll() {
        return friendLinkRepository.findAll();
    }

    public BlogFriendLink save(BlogFriendLinkDTO dto) {
        BlogFriendLink link = new BlogFriendLink();
        link.setName(dto.getName());
        link.setUrl(dto.getUrl());
        link.setLogo(dto.getLogo() == null ? "" : dto.getLogo());
        link.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        link.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        link.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return friendLinkRepository.save(link);
    }

    public BlogFriendLink update(Long id, BlogFriendLinkDTO dto) {
        BlogFriendLink link = friendLinkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("友链不存在: " + id));
        link.setName(dto.getName());
        link.setUrl(dto.getUrl());
        link.setLogo(dto.getLogo() == null ? "" : dto.getLogo());
        link.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        link.setSortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder());
        link.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        return friendLinkRepository.save(link);
    }

    public void delete(Long id) {
        if (!friendLinkRepository.existsById(id)) {
            throw new RuntimeException("友链不存在: " + id);
        }
        friendLinkRepository.deleteById(id);
    }
}
