package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("poverty_project")
public class PovertyProject extends BaseEntity {

    private String projectName;

    private String projectCode;

    private String projectType;

    private String description;

    private BigDecimal totalBudget;

    private BigDecimal allocatedAmount;

    private BigDecimal usedAmount;

    private LocalDate startDate;

    private LocalDate endDate;

    private String responsibleDepartment;

    private String responsiblePerson;

    private String contactPhone;

    private String coverageArea;

    private Integer benefitedFarmers;

    private Integer progress;

    private String status;
}
