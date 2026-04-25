package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FundAllocationDTO {

    private Long id;

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    private String allocationNo;

    @NotNull(message = "拨付日期不能为空")
    private LocalDate allocationDate;

    @NotNull(message = "拨付金额不能为空")
    @DecimalMin(value = "0.01", message = "拨付金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "资金用途不能为空")
    private String purpose;

    private String payerAccount;

    private String payeeAccount;

    private String payeeName;

    private String approvalStatus;

    private String approver;

    private String approvalComment;

    private Integer status;
}
