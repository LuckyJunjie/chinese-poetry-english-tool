package com.poetry.service;

import com.poetry.dto.*;

/**
 * LLM服务接口
 */
public interface LlmService {
    
    /**
     * 审核诗歌
     */
    LlmReviewResponse reviewPoem(LlmReviewRequest request);
    
    /**
     * 优化翻译
     */
    String optimizeTranslation(String contentCn, String currentTranslation, String style);
    
    /**
     * 优化文化小贴士
     */
    String optimizeCulturalTip(String contentCn, String style);
    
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
     * 生成书籍标题列表
     */
    java.util.List<TitleItem> generateBookTitles(String bookName, Integer expectedCount);
    
    /**
     * 标题项
     */
    class TitleItem {
        private String title;
        private String author;
        private String dynasty;
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getDynasty() { return dynasty; }
        public void setDynasty(String dynasty) { this.dynasty = dynasty; }
    }
}
