package com.poetry.service;

import com.poetry.dto.*;
import com.poetry.mapper.BatchTaskMapper;
import com.poetry.mapper.PoemMapper;
import com.poetry.model.BatchTask;
import com.poetry.model.Poem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 批量任务服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchServiceImpl implements BatchService {
    
    private final BatchTaskMapper batchTaskMapper;
    private final PoemMapper poemMapper;
    private final PoemService poemService;
    private final LlmService llmService;
    
    @Override
    @Transactional
    public BatchProgressDTO batchGenerate(BatchGenerateRequest request) {
        // 创建批量任务
        BatchTask task = new BatchTask();
        task.setType(BatchTask.TaskType.generate);
        task.setStatus(BatchTask.TaskStatus.running);
        task.setTotal(request.getTitles().size());
        task.setCompleted(0);
        task.setFailed(0);
        batchTaskMapper.insert(task);
        
        // 异步执行
        executeBatchGenerateAsync(task.getId(), request);
        
        // 返回进度
        return buildProgressDTO(task);
    }
    
    @Async
    public void executeBatchGenerateAsync(Long taskId, BatchGenerateRequest request) {
        BatchTask task = batchTaskMapper.selectById(taskId);
        List<BatchPoemItem> results = new ArrayList<>();
        
        for (String title : request.getTitles()) {
            try {
                // 模拟生成过程
                // 1. 获取原文(这里简化处理)
                String contentCn = "示例诗歌内容: " + title;
                
                // 2. 生成翻译
                String translation = llmService.generateTranslation(contentCn, "fluent");
                
                // 3. 生成拼音
                String pinyin = llmService.generatePinyin(contentCn);
                
                // 4. 提取生词
                List<String> keywords = llmService.extractKeywords(contentCn, translation);
                
                // 5. 生成文化小贴士
                String culturalTip = llmService.generateCulturalTip(contentCn, "friendly");
                
                // 6. 保存诗歌
                Poem poem = new Poem();
                poem.setTitleCn(title);
                poem.setAuthor(request.getDefaultAuthor());
                poem.setDynasty(request.getDefaultDynasty());
                poem.setContentCn(contentCn);
                poem.setPinyinJson(pinyin);
                poem.setTranslationDraft(translation);
                poem.setKeywords(String.join(",", keywords));
                poem.setCulturalTip(culturalTip);
                poem.setStatus(Poem.PoemStatus.draft);
                poem.setBatchTaskId(taskId);
                
                if (request.getDefaultIsFree() != null) {
                    poem.setIsFree(request.getDefaultIsFree());
                }
                
                poemMapper.insert(poem);
                
                task.setCompleted(task.getCompleted() + 1);
                
                BatchPoemItem item = new BatchPoemItem();
                item.setTitle(title);
                item.setStatus("success");
                results.add(item);
                
            } catch (Exception e) {
                log.error("生成诗歌失败: {}", title, e);
                task.setFailed(task.getFailed() + 1);
                
                BatchPoemItem item = new BatchPoemItem();
                item.setTitle(title);
                item.setStatus("failed");
                item.setErrorMessage(e.getMessage());
                results.add(item);
            }
            
            // 更新任务进度
            task.setStatus(BatchTask.TaskStatus.running);
            batchTaskMapper.updateById(task);
        }
        
        // 完成任务
        task.setStatus(BatchTask.TaskStatus.completed);
        task.setCompletedAt(LocalDateTime.now());
        batchTaskMapper.updateById(task);
    }
    
    @Override
    @Transactional
    public BatchProgressDTO batchReview(BatchReviewRequest request) {
        BatchTask task = new BatchTask();
        task.setType(BatchTask.TaskType.review);
        task.setStatus(BatchTask.TaskStatus.running);
        task.setTotal(request.getPoemIds().size());
        task.setCompleted(0);
        task.setFailed(0);
        batchTaskMapper.insert(task);
        
        // 异步执行
        executeBatchReviewAsync(task.getId(), request);
        
        return buildProgressDTO(task);
    }
    
    @Async
    public void executeBatchReviewAsync(Long taskId, BatchReviewRequest request) {
        BatchTask task = batchTaskMapper.selectById(taskId);
        
        for (Long poemId : request.getPoemIds()) {
            try {
                poemService.submitForReview(poemId);
                task.setCompleted(task.getCompleted() + 1);
            } catch (Exception e) {
                log.error("审核诗歌失败: {}", poemId, e);
                task.setFailed(task.getFailed() + 1);
            }
            
            batchTaskMapper.updateById(task);
        }
        
        task.setStatus(BatchTask.TaskStatus.completed);
        task.setCompletedAt(LocalDateTime.now());
        batchTaskMapper.updateById(task);
    }
    
    @Override
    public BatchProgressDTO getTaskProgress(Long taskId) {
        BatchTask task = batchTaskMapper.selectById(taskId);
        return buildProgressDTO(task);
    }
    
    @Override
    public List<BatchProgressDTO> listTasks(String type, Integer page, Integer size) {
        // 实现分页查询
        return List.of();
    }
    
    @Override
    @Transactional
    public void batchApprove(List<Long> poemIds) {
        for (Long id : poemIds) {
            Poem poem = poemMapper.selectById(id);
            if (poem != null) {
                poem.setStatus(Poem.PoemStatus.reviewed);
                poemMapper.updateById(poem);
            }
        }
    }
    
    @Override
    @Transactional
    public void batchDelete(List<Long> poemIds) {
        for (Long id : poemIds) {
            poemMapper.deleteById(id);
        }
    }
    
    @Override
    public String exportReport(Long taskId) {
        // 实现CSV导出
        return "title,author,status,score\n";
    }
    
    private BatchProgressDTO buildProgressDTO(BatchTask task) {
        BatchProgressDTO dto = new BatchProgressDTO();
        dto.setTaskId(task.getId());
        dto.setStatus(task.getStatus().name());
        dto.setTotal(task.getTotal());
        dto.setCompleted(task.getCompleted());
        dto.setFailed(task.getFailed());
        return dto;
    }
}
