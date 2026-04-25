package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("farmer")
public class Farmer extends BaseEntity {

    private Long userId;

    private String realName;

    private String idCard;

    private String phone;

    private Integer gender;

    private LocalDate birthday;

    private String address;

    private String village;

    private String povertyLevel;

    private Integer familySize;

    private String incomeSource;

    private BigDecimal annualIncome;

    private String workStatus;

    private String healthStatus;

    private String housingCondition;

    private String description;

    private Integer status;
}
