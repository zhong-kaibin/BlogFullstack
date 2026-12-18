package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class BlogTagDTO {
    private Long id;

    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50, message = "标签名称不能超过50字")
    private String name;

    private String slug;

    @Size(max = 20, message = "颜色不能超过20字")
    private String color = "";
}
