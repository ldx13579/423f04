package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PovertyProjectDTO {

    private Long id;

    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    private String projectCode;

    @NotBlank(message = "项目类型不能为空")
    private String projectType;

    private String description;

    @NotNull(message = "项目总预算不能为空")
    @DecimalMin(value = "0.01", message = "项目总预算必须大于0")
    private BigDecimal totalBudget;

    private BigDecimal allocatedAmount;

    private BigDecimal usedAmount;

    @NotNull(message = "项目开始日期不能为空")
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
