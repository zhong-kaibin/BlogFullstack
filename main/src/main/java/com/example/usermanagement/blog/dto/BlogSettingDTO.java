package com.example.usermanagement.blog.dto;

import lombok.Data;

@Data
public class BlogSettingDTO {
    private String settingKey;
    private String settingValue;
    private String description = "";
}
