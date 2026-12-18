package com.example.usermanagement.blog.repository;

import com.example.usermanagement.blog.entity.BlogSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogSettingRepository extends JpaRepository<BlogSetting, String> {
}
