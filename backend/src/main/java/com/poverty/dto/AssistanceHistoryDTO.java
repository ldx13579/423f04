package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AssistanceHistoryDTO {

    private Long id;

    @NotNull(message = "农户ID不能为空")
    private Long farmerId;

    @NotNull(message = "帮扶日期不能为空")
    private LocalDate assistanceDate;

    @NotBlank(message = "帮扶类型不能为空")
    private String assistanceType;

    @NotBlank(message = "帮扶内容不能为空")
    private String assistanceContent;

    private BigDecimal assistanceAmount;

    private String assistanceUnit;

    private String assistancePerson;

    private Long projectId;

    private String effectDescription;

    private Integer status;
}
