package com.poetry.service;

import java.util.List;
import java.util.Map;

/**
 * 书籍服务接口
 */
public interface BookService {
    
    /**
     * 生成书籍标题列表
     */
    Map<String, Object> generateBookTitles(String bookName, Integer expectedCount, Integer maxAttempts);
    
    /**
     * 获取任务进度
     */
    Map<String, Object> getTitleTaskProgress(Long taskId);
    
    /**
     * 确认标题列表
     */
    void confirmTitles(Long taskId, List<Map<String, String>> titles);
    
    /**
     * 导出CSV
     */
    String exportTitlesCsv(Long taskId);
}
