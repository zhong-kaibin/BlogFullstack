package com.example.usermanagement.blog.service;

import com.example.usermanagement.blog.dto.BlogSettingDTO;
import com.example.usermanagement.blog.entity.BlogSetting;
import com.example.usermanagement.blog.repository.BlogSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BlogSettingService {

    @Autowired
    private BlogSettingRepository settingRepository;

    public Map<String, String> getAllAsMap() {
        Map<String, String> result = new LinkedHashMap<>();
        for (BlogSetting s : settingRepository.findAll()) {
            result.put(s.getSettingKey(), s.getSettingValue());
        }
        return result;
    }

    public List<BlogSetting> findAll() {
        return settingRepository.findAll();
    }

    public BlogSetting save(BlogSettingDTO dto) {
        BlogSetting setting = settingRepository.findById(dto.getSettingKey())
                .orElseGet(BlogSetting::new);
        setting.setSettingKey(dto.getSettingKey());
        setting.setSettingValue(dto.getSettingValue());
        setting.setDescription(dto.getDescription() == null ? "" : dto.getDescription());
        return settingRepository.save(setting);
    }

    public void delete(String key) {
        settingRepository.deleteById(key);
    }
}
