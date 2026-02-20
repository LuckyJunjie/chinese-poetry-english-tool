package com.poetry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poetry.model.Poem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 诗歌Mapper接口
 */
@Mapper
public interface PoemMapper extends BaseMapper<Poem> {
    
    /**
     * 统计各状态诗歌数量
     */
    List<Map<String, Object>> countByStatus();
    
    /**
     * 统计最近N天新增数量
     */
    Integer countRecentDays(@Param("days") Integer days);
    
    /**
     * 查询待审核数量
     */
    Integer countPendingReview();
    
    /**
     * 查询最近更新的诗歌
     */
    List<Poem> selectRecentUpdated(@Param("limit") Integer limit);
    
    /**
     * 分页查询诗歌
     */
    @Select("<script>" +
            "SELECT * FROM poems " +
            "<where>" +
            "<if test='status != null and status != \"\"'> AND status = #{status} </if>" +
            "</where>" +
            "ORDER BY updated_at DESC" +
            "</script>")
    IPage<Poem> selectByPage(Page<Poem> page, @Param("status") String status);
    
    /**
     * 统计免费诗歌数量
     */
    @Select("SELECT COUNT(*) FROM poems WHERE is_free = TRUE")
    long countFreePoems();
}
