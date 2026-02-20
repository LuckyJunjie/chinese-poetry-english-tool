package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.model.Poet;
import org.apache.ibatis.annotations.Mapper;

/**
 * 诗人Mapper
 */
@Mapper
public interface PoetMapper extends BaseMapper<Poet> {
}
