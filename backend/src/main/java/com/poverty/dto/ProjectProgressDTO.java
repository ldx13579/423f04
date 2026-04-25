package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class ProjectProgressDTO {

    private Long id;

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotNull(message = "进度记录日期不能为空")
    private LocalDate progressDate;

    @NotNull(message = "进度值不能为空")
    @Min(value = 0, message = "进度值不能小于0")
    @Max(value = 100, message = "进度值不能大于100")
    private Integer progressValue;

    @NotBlank(message = "进度内容描述不能为空")
    private String progressContent;

    private String attachmentUrl;

    private String recorder;

    private Integer status;
}
