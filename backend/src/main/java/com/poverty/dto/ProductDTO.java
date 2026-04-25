package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {

    private Long id;

    @NotNull(message = "农户ID不能为空")
    private Long farmerId;

    private Long categoryId;

    @NotBlank(message = "产品名称不能为空")
    private String name;

    private String coverImage;

    private List<String> imageList;

    private String description;

    @NotBlank(message = "产地不能为空")
    private String origin;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "库存不能为空")
    private Integer stock;

    private String unit;

    private String specifications;

    private String qualityCertificate;

    private Integer isQualified;

    private String shelfLife;

    private String storageCondition;

    private Integer isRecommended;

    private Integer status;

    private String auditStatus;

    private String auditComment;
}
