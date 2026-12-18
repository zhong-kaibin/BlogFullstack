package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogFriendLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogFriendLinkRepository extends JpaRepository<BlogFriendLink, Long> {
    List<BlogFriendLink> findByStatusOrderBySortOrderAscIdAsc(Integer status);
}
