package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ProductCategoryDTO {

    private Long id;

    @NotBlank(message = "分类名称不能为空")
    private String name;

    private Long parentId;

    private Integer sort;

    private String icon;

    private Integer status;
}
