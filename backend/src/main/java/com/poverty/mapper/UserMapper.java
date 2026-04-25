package com.poverty.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poverty.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
