package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Product extends BaseEntity {

    private Long farmerId;

    private Long categoryId;

    private String name;

    private String coverImage;

    private String images;

    private String description;

    private String origin;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private String unit;

    private String specifications;

    private String qualityCertificate;

    private Integer isQualified;

    private String shelfLife;

    private String storageCondition;

    private Integer viewCount;

    private Integer salesCount;

    private Integer isRecommended;

    private Integer status;

    private String auditStatus;

    private String auditComment;
}
