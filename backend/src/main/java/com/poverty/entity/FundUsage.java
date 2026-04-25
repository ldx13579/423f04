package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_usage")
public class FundUsage extends BaseEntity {

    private Long allocationId;

    private Long projectId;

    private LocalDate usageDate;

    private BigDecimal amount;

    private String usageContent;

    private String voucherUrl;

    private String operator;

    private Integer status;
}
