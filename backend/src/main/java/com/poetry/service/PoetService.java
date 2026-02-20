package com.poetry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.poetry.dto.PageResponse;
import com.poetry.model.Poet;

/**
 * 诗人服务接口
 */
public interface PoetService extends IService<Poet> {
    
    /**
     * 创建诗人
     */
    Poet createPoet(Poet poet);
    
    /**
     * 更新诗人
     */
    Poet updatePoet(Long id, Poet poet);
    
    /**
     * 删除诗人
     */
    void deletePoet(Long id);
    
    /**
     * 获取诗人详情
     */
    Poet getPoetById(Long id);
    
    /**
     * 分页查询诗人
     */
    PageResponse<Poet> listPoets(Integer page, Integer size);
    
    /**
     * 获取诗人统计信息（包含诗歌数量）
     */
    java.util.List<Poet> listPoetsWithCount();
}
