package com.poverty.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CreateOrderDTO {

    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    private List<Long> cartIds;

    private List<OrderItemDTO> items;

    private String remark;

    private String enterpriseName;

    private String enterpriseContact;
}
