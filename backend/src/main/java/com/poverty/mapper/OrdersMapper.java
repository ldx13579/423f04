package com.poverty.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poverty.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrdersMapper extends BaseMapper<Orders> {
}
