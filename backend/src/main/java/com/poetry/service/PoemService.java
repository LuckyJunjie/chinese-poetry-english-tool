package com.poetry.service;

import com.poetry.dto.*;
import com.poetry.model.Poem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 诗歌服务接口
 */
public interface PoemService extends IService<Poem> {
    
    /**
     * 创建诗歌
     */
    Poem createPoem(PoemEditDTO dto);
    
    /**
     * 更新诗歌
     */
    Poem updatePoem(Long id, PoemEditDTO dto);
    
    /**
     * 删除诗歌
     */
    void deletePoem(Long id);
    
    /**
     * 获取诗歌详情
     */
    Poem getPoemById(Long id);
    
    /**
     * 提交审核
     */
    LlmReviewResponse submitForReview(Long id);
    
    /**
     * 一键优化
     */
    Poem optimizePoem(Long id, String field);
    
    /**
     * 发布诗歌
     */
    void publishPoem(Long id);
    
    /**
     * 生成拼音
     */
    String generatePinyin(String contentCn);
    
    /**
     * 生成翻译
     */
    String generateTranslation(String contentCn, String style);
    
    /**
     * 生成文化小贴士
     */
    String generateCulturalTip(String contentCn, String style);
    
    /**
     * 提取生词
     */
    java.util.List<String> extractKeywords(String contentCn, String translation);
    
    /**
     * 获取仪表盘数据
     */
    DashboardDTO getDashboard();
    
    /**
     * 分页查询诗歌
     */
    PageResponse<Poem> listPoems(String status, Long tagId, Integer page, Integer size);
}
