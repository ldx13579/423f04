package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("assistance_history")
public class AssistanceHistory extends BaseEntity {

    private Long farmerId;

    private String farmerName;

    private String farmerIdCard;

    private LocalDate assistanceDate;

    private String assistanceType;

    private String assistanceContent;

    private BigDecimal assistanceAmount;

    private String assistanceUnit;

    private String assistancePerson;

    private Long projectId;

    private String effectDescription;

    private Integer status;
}
