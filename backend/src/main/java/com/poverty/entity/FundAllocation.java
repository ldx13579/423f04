package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fund_allocation")
public class FundAllocation extends BaseEntity {

    private Long projectId;

    private String allocationNo;

    private LocalDate allocationDate;

    private BigDecimal amount;

    private BigDecimal frozenAmount;

    private String purpose;

    private String payerAccount;

    private String payeeAccount;

    private String payeeName;

    private String approvalStatus;

    private String approver;

    private LocalDateTime approvalTime;

    private String approvalComment;

    private Integer status;
}
