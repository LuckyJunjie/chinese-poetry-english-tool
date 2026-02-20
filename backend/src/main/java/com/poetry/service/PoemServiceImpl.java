package com.poetry.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.dto.*;
import com.poetry.exception.BusinessException;
import com.poetry.exception.ResourceNotFoundException;
import com.poetry.mapper.PoemMapper;
import com.poetry.model.Poem;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 诗歌服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PoemServiceImpl extends ServiceImpl<PoemMapper, Poem> implements PoemService {
    
    private final PoemMapper poemMapper;
    private final LlmService llmService;
    private final ObjectMapper objectMapper;
    
    private static final int MAX_FREE_POEMS = 5;
    
    @Override
    @Transactional
    public Poem createPoem(PoemEditDTO dto) {
        // 检查免费诗歌数量限制
        if (Boolean.TRUE.equals(dto.getIsFree())) {
            long freeCount = getFreePoemsCount();
            if (freeCount >= MAX_FREE_POEMS) {
                throw new BusinessException("免费诗歌数量已达上限(" + MAX_FREE_POEMS + "首)");
            }
        }
        
        Poem poem = mapDtoToEntity(dto);
        poem.setStatus(Poem.PoemStatus.draft);
        poemMapper.insert(poem);
        log.info("创建诗歌成功: id={}, title={}", poem.getId(), poem.getTitleCn());
        return poem;
    }
    
    @Override
    @Transactional
    public Poem updatePoem(Long id, PoemEditDTO dto) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        
        // 检查免费诗歌数量限制
        if (Boolean.TRUE.equals(dto.getIsFree()) && !Boolean.TRUE.equals(poem.getIsFree())) {
            long freeCount = getFreePoemsCount();
            if (freeCount >= MAX_FREE_POEMS) {
                throw new BusinessException("免费诗歌数量已达上限(" + MAX_FREE_POEMS + "首)");
            }
        }
        
        // 更新属性
        poem.setTitleCn(dto.getTitleCn());
        poem.setTitleEn(dto.getTitleEn());
        poem.setAuthor(dto.getAuthor());
        poem.setDynasty(dto.getDynasty());
        poem.setContentCn(dto.getContentCn());
        poem.setPinyinJson(dto.getPinyinJson());
        poem.setTranslationDraft(dto.getTranslationDraft());
        poem.setTranslationPublished(dto.getTranslationPublished());
        
        // 处理生词列表
        if (dto.getKeywords() != null) {
            try {
                poem.setKeywords(objectMapper.writeValueAsString(dto.getKeywords()));
            } catch (JsonProcessingException e) {
                log.error("序列化生词失败", e);
            }
        }
        
        poem.setCulturalTip(dto.getCulturalTip());
        poem.setAudioUrl(dto.getAudioUrl());
        poem.setImageUrl(dto.getImageUrl());
        poem.setDifficulty(dto.getDifficulty());
        poem.setIsFree(dto.getIsFree());
        
        // 处理标签
        if (dto.getTagIds() != null) {
            try {
                poem.setTagIds(objectMapper.writeValueAsString(dto.getTagIds()));
            } catch (JsonProcessingException e) {
                log.error("序列化标签失败", e);
            }
        }
        
        poemMapper.updateById(poem);
        log.info("更新诗歌成功: id={}, title={}", id, poem.getTitleCn());
        return poem;
    }
    
    @Override
    @Transactional
    public void deletePoem(Long id) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        poemMapper.deleteById(id);
        log.info("删除诗歌成功: id={}", id);
    }
    
    @Override
    public Poem getPoemById(Long id) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        return poem;
    }
    
    @Override
    public LlmReviewResponse submitForReview(Long id) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        
        LlmReviewRequest request = new LlmReviewRequest();
        request.setPoemId(id);
        request.setContentCn(poem.getContentCn());
        request.setTranslation(poem.getTranslationDraft());
        request.setPinyinJson(poem.getPinyinJson());
        
        // 解析生词
        try {
            if (poem.getKeywords() != null) {
                List<String> keywords = objectMapper.readValue(poem.getKeywords(), 
                    new TypeReference<List<String>>() {});
                request.setKeywords(keywords);
            } else {
                request.setKeywords(List.of());
            }
        } catch (JsonProcessingException e) {
            request.setKeywords(List.of());
        }
        
        request.setCulturalTip(poem.getCulturalTip());
        
        // 调用LLM审核
        long startTime = System.currentTimeMillis();
        LlmReviewResponse response = llmService.reviewPoem(request);
        long elapsed = System.currentTimeMillis() - startTime;
        
        // 保存审核报告
        try {
            poem.setLlmReviewReport(objectMapper.writeValueAsString(response));
            poem.setLlmReviewedAt(java.time.LocalDateTime.now());
            
            // 设置审核状态
            if ("A".equals(response.getOverallGrade()) || "B".equals(response.getOverallGrade())) {
                poem.setLlmReviewStatus(Poem.LlmReviewStatus.passed);
            } else if ("C".equals(response.getOverallGrade())) {
                poem.setLlmReviewStatus(Poem.LlmReviewStatus.warning);
            } else {
                poem.setLlmReviewStatus(Poem.LlmReviewStatus.failed);
            }
            
            poemMapper.updateById(poem);
            log.info("诗歌审核完成: id={}, grade={}, 耗时={}ms", id, response.getOverallGrade(), elapsed);
        } catch (JsonProcessingException e) {
            log.error("保存审核报告失败", e);
        }
        
        return response;
    }
    
    @Override
    public Poem optimizePoem(Long id, String field) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        
        switch (field) {
            case "translation" -> {
                if (poem.getTranslationDraft() == null) {
                    throw new BusinessException("请先填写翻译内容");
                }
                String optimized = llmService.optimizeTranslation(
                    poem.getContentCn(), poem.getTranslationDraft(), "fluent");
                poem.setTranslationDraft(optimized);
            }
            case "culturalTip" -> {
                String tip = llmService.optimizeCulturalTip(poem.getContentCn(), "friendly");
                poem.setCulturalTip(tip);
            }
            case "pinyin" -> {
                String pinyin = llmService.generatePinyin(poem.getContentCn());
                poem.setPinyinJson(pinyin);
            }
            default -> throw new BusinessException("不支持的优化字段: " + field);
        }
        
        poemMapper.updateById(poem);
        log.info("诗歌优化成功: id={}, field={}", id, field);
        return poem;
    }
    
    @Override
    @Transactional
    public void publishPoem(Long id) {
        Poem poem = poemMapper.selectById(id);
        if (poem == null) {
            throw new ResourceNotFoundException("Poem", id);
        }
        
        // 只有审核通过才能发布
        if (poem.getLlmReviewStatus() != Poem.LlmReviewStatus.passed) {
            throw new BusinessException("请先通过LLM审核后再发布");
        }
        
        poem.setStatus(Poem.PoemStatus.published);
        poemMapper.updateById(poem);
        log.info("诗歌发布成功: id={}", id);
    }
    
    @Override
    public String generatePinyin(String contentCn) {
        if (contentCn == null || contentCn.isBlank()) {
            throw new BusinessException("原文不能为空");
        }
        return llmService.generatePinyin(contentCn);
    }
    
    @Override
    public String generateTranslation(String contentCn, String style) {
        if (contentCn == null || contentCn.isBlank()) {
            throw new BusinessException("原文不能为空");
        }
        return llmService.generateTranslation(contentCn, style);
    }
    
    @Override
    public String generateCulturalTip(String contentCn, String style) {
        if (contentCn == null || contentCn.isBlank()) {
            throw new BusinessException("原文不能为空");
        }
        return llmService.generateCulturalTip(contentCn, style);
    }
    
    @Override
    public List<String> extractKeywords(String contentCn, String translation) {
        if (contentCn == null || contentCn.isBlank()) {
            throw new BusinessException("原文不能为空");
        }
        if (translation == null || translation.isBlank()) {
            throw new BusinessException("翻译不能为空");
        }
        return llmService.extractKeywords(contentCn, translation);
    }
    
    @Override
    public DashboardDTO getDashboard() {
        DashboardDTO dto = new DashboardDTO();
        
        // 统计各状态数量
        List<Map<String, Object>> counts = poemMapper.countByStatus();
        for (Map<String, Object> count : counts) {
            String status = (String) count.get("status");
            Long num = ((Number) count.get("count")).longValue();
            switch (status) {
                case "published" -> dto.setPublishedPoems(num);
                case "draft" -> dto.setDraftPoems(num);
                case "pending_review" -> dto.setPendingReviewPoems(num);
            }
        }
        
        dto.setTotalPoems(
            (dto.getPublishedPoems() != null ? dto.getPublishedPoems() : 0L) +
            (dto.getDraftPoems() != null ? dto.getDraftPoems() : 0L) +
            (dto.getPendingReviewPoems() != null ? dto.getPendingReviewPoems() : 0L)
        );
        
        // 最近7天
        dto.setRecent7DaysCount(poemMapper.countRecentDays(7));
        
        // 待处理任务
        dto.setPendingReviewPoems(poemMapper.countPendingReview());
        
        return dto;
    }
    
    /**
     * 获取免费诗歌数量
     */
    private long getFreePoemsCount() {
        return poemMapper.countFreePoems();
    }
    
    @Override
    public PageResponse<Poem> listPoems(String status, Long tagId, Integer page, Integer size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Poem> pageObj = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        
        IPage<Poem> result = poemMapper.selectByPage(pageObj, status);
        
        return PageResponse.of(
            result.getRecords(),
            result.getTotal(),
            (int) result.getCurrent(),
            (int) result.getSize()
        );
    }
    
    /**
     * DTO 转 Entity
     */
    private Poem mapDtoToEntity(PoemEditDTO dto) {
        Poem poem = new Poem();
        poem.setTitleCn(dto.getTitleCn());
        poem.setTitleEn(dto.getTitleEn());
        poem.setAuthor(dto.getAuthor());
        poem.setDynasty(dto.getDynasty());
        poem.setContentCn(dto.getContentCn());
        poem.setPinyinJson(dto.getPinyinJson());
        poem.setTranslationDraft(dto.getTranslationDraft());
        poem.setTranslationPublished(dto.getTranslationPublished());
        
        if (dto.getKeywords() != null) {
            try {
                poem.setKeywords(objectMapper.writeValueAsString(dto.getKeywords()));
            } catch (JsonProcessingException e) {
                log.error("序列化生词失败", e);
            }
        }
        
        poem.setCulturalTip(dto.getCulturalTip());
        poem.setAudioUrl(dto.getAudioUrl());
        poem.setImageUrl(dto.getImageUrl());
        poem.setDifficulty(dto.getDifficulty() != null ? dto.getDifficulty() : 1);
        poem.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : false);
        
        if (dto.getTagIds() != null) {
            try {
                poem.setTagIds(objectMapper.writeValueAsString(dto.getTagIds()));
            } catch (JsonProcessingException e) {
                log.error("序列化标签失败", e);
            }
        }
        
        return poem;
    }
}
