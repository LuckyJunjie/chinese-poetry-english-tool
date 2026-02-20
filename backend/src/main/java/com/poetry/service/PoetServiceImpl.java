package com.poetry.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.poetry.dto.PageResponse;
import com.poetry.exception.ResourceNotFoundException;
import com.poetry.mapper.PoetMapper;
import com.poetry.model.Poet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 诗人服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PoetServiceImpl extends ServiceImpl<PoetMapper, Poet> implements PoetService {
    
    @Override
    @Transactional
    public Poet createPoet(Poet poet) {
        save(poet);
        log.info("创建诗人成功: id={}, name={}", poet.getId(), poet.getName());
        return poet;
    }
    
    @Override
    @Transactional
    public Poet updatePoet(Long id, Poet poet) {
        Poet existing = getById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Poet", id);
        }
        
        poet.setId(id);
        updateById(poet);
        log.info("更新诗人成功: id={}", id);
        return poet;
    }
    
    @Override
    @Transactional
    public void deletePoem(Long id) {
        Poet poet = getById(id);
        if (poet == null) {
            throw new ResourceNotFoundException("Poet", id);
        }
        removeById(id);
        log.info("删除诗人成功: id={}", id);
    }
    
    @Override
    public Poet getPoetById(Long id) {
        Poet poet = getById(id);
        if (poet == null) {
            throw new ResourceNotFoundException("Poet", id);
        }
        return poet;
    }
    
    @Override
    public PageResponse<Poet> listPoets(Integer page, Integer size) {
        Page<Poet> pageObj = new Page<>(page, size);
        Page<Poet> result = page(pageObj);
        
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            (int) result.getCurrent(),
            (int) result.getSize()
        );
    }
    
    @Override
    public List<Poet> listPoetsWithCount() {
        // 简单实现，实际应该关联查询诗歌数量
        return list();
    }
}
