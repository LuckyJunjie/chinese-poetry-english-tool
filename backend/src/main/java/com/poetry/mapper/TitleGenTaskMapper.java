package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.poetry.model.TitleGenTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 书籍标题生成任务Mapper
 */
@Mapper
public interface TitleGenTaskMapper extends BaseMapper<TitleGenTask> {
}
