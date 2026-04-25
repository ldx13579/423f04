package com.poverty.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_status_log")
public class OrderStatusLog extends BaseEntity {

    private Long orderId;

    private String orderNo;

    private String fromStatus;

    private String toStatus;

    private String operatorType;

    private Long operatorId;

    private String operatorName;

    private String operationDesc;

    private String remark;

    private Integer status;
}
