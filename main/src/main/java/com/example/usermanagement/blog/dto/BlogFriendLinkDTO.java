package com.example.usermanagement.blog.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class BlogFriendLinkDTO {
    private Long id;

    @NotBlank(message = "站点名称不能为空")
    @Size(max = 50, message = "站点名称不能超过50字")
    private String name;

    @NotBlank(message = "站点地址不能为空")
    @Size(max = 255, message = "站点地址不能超过255字")
    private String url;

    private String logo = "";

    @Size(max = 255, message = "简介不能超过255字")
    private String description = "";

    private Integer sortOrder = 0;

    private Integer status = 1;
}
