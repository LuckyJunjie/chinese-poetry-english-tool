package com.poetry.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.poetry.dto.PageResponse;
import com.poetry.exception.ResourceNotFoundException;
import com.poetry.mapper.TagMapper;
import com.poetry.model.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 标签服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
    
    @Override
    @Transactional
    public Tag createTag(Tag tag) {
        save(tag);
        log.info("创建标签成功: id={}, name={}", tag.getId(), tag.getNameCn());
        return tag;
    }
    
    @Override
    @Transactional
    public Tag updateTag(Long id, Tag tag) {
        Tag existing = getById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Tag", id);
        }
        
        tag.setId(id);
        updateById(tag);
        log.info("更新标签成功: id={}", id);
        return tag;
    }
    
    @Override
    @Transactional
    public void deleteTag(Long id) {
        Tag tag = getById(id);
        if (tag == null) {
            throw new ResourceNotFoundException("Tag", id);
        }
        removeById(id);
        log.info("删除标签成功: id={}", id);
    }
    
    @Override
    public PageResponse<Tag> listTags(Integer page, Integer size) {
        Page<Tag> pageObj = new Page<>(page, size);
        Page<Tag> result = page(pageObj);
        
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            (int) result.getCurrent(),
            (int) result.getSize()
        );
    }
}
