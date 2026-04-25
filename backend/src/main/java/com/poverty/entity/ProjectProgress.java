package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("project_progress")
public class ProjectProgress extends BaseEntity {

    private Long projectId;

    private LocalDate progressDate;

    private Integer progressValue;

    private String progressContent;

    private String attachmentUrl;

    private String recorder;

    private Integer status;
}
