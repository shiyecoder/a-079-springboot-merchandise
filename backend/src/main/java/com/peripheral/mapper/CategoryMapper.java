package com.peripheral.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.peripheral.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
