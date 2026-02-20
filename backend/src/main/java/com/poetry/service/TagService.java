package com.poetry.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.poetry.dto.PageResponse;
import com.poetry.model.Tag;

/**
 * 标签服务接口
 */
public interface TagService extends IService<Tag> {
    
    /**
     * 创建标签
     */
    Tag createTag(Tag tag);
    
    /**
     * 更新标签
     */
    Tag updateTag(Long id, Tag tag);
    
    /**
     * 删除标签
     */
    void deleteTag(Long id);
    
    /**
     * 分页查询标签
     */
    PageResponse<Tag> listTags(Integer page, Integer size);
}
