package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class BlogCategoryDTO {
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称不能超过50字")
    private String name;

    private String slug;

    @Size(max = 255, message = "描述不能超过255字")
    private String description = "";

    private Long parentId = 0L;

    private Integer sortOrder = 0;

    private Integer status = 1;
}
