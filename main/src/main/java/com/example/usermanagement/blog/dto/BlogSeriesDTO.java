package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class BlogSeriesDTO {
    private Long id;

    @NotBlank(message = "专栏名称不能为空")
    @Size(max = 100, message = "专栏名称不能超过100字")
    private String name;

    private String slug;

    @Size(max = 500, message = "简介不能超过500字")
    private String description = "";

    private String coverImage = "";

    private Long authorId;

    private Integer sortOrder = 0;

    private Integer status = 1;
}
