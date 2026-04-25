package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItem extends BaseEntity {

    private Long orderId;

    private String orderNo;

    private Long productId;

    private Long farmerId;

    private String productName;

    private String productImage;

    private BigDecimal unitPrice;

    private Integer quantity;

    private String unit;

    private BigDecimal totalAmount;

    private String specifications;

    private String origin;

    private Integer status;
}
