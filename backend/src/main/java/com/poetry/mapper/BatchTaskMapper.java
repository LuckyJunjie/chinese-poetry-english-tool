package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.model.BatchTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 批量任务Mapper
 */
@Mapper
public interface BatchTaskMapper extends BaseMapper<BatchTask> {
}
