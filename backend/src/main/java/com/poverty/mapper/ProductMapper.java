package com.poverty.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poverty.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
