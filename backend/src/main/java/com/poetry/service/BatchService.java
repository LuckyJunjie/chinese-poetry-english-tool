package com.poetry.service;

import com.poetry.dto.*;
import java.util.List;

/**
 * 批量任务服务接口
 */
public interface BatchService {
    
    /**
     * 批量生成诗歌
ProgressDTO batchGenerate     */
    Batch(BatchGenerateRequest request);
    
    /**
     * 批量审核诗歌
     */
    BatchProgressDTO batchReview(BatchReviewRequest request);
    
    /**
     * 获取任务进度
     */
    BatchProgressDTO getTaskProgress(Long taskId);
    
    /**
     * 获取任务列表
     */
    List<BatchProgressDTO> listTasks(String type, Integer page, Integer size);
    
    /**
     * 批量通过
     */
    void batchApprove(List<Long> poemIds);
    
    /**
     * 批量删除
     */
    void batchDelete(List<Long> poemIds);
    
    /**
     * 导出审核报告
     */
    String exportReport(Long taskId);
}
