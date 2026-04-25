package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FundUsageDTO {

    private Long id;

    @NotNull(message = "拨付记录ID不能为空")
    private Long allocationId;

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotNull(message = "使用日期不能为空")
    private LocalDate usageDate;

    @NotNull(message = "使用金额不能为空")
    @DecimalMin(value = "0.01", message = "使用金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "使用内容不能为空")
    private String usageContent;

    private String voucherUrl;

    private String operator;

    private Integer status;
}
