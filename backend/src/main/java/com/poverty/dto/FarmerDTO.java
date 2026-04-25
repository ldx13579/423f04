package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FarmerDTO {

    private Long id;

    private Long userId;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String realName;

    @Size(max = 18, message = "身份证号长度不能超过18个字符")
    private String idCard;

    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private Integer gender;

    private LocalDate birthday;

    @NotBlank(message = "家庭住址不能为空")
    @Size(max = 500, message = "家庭住址长度不能超过500个字符")
    private String address;

    @Size(max = 100, message = "所属村庄长度不能超过100个字符")
    private String village;

    @NotBlank(message = "贫困等级不能为空")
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
