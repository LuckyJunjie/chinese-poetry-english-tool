package com.poetry.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.mapper.TitleGenTaskMapper;
import com.poetry.model.TitleGenTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 书籍服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    
    private final TitleGenTaskMapper titleGenTaskMapper;
    private final LlmService llmService;
    private final ObjectMapper objectMapper;
    
    @Override
    public Map<String, Object> generateBookTitles(String bookName, Integer expectedCount, Integer maxAttempts) {
        // 创建任务
        TitleGenTask task = new TitleGenTask();
        task.setBookName(bookName);
        task.setExpectedCount(expectedCount);
        task.setMaxAttempts(maxAttempts != null ? maxAttempts : 3);
        task.setAttemptsMade(0);
        task.setStatus(TitleGenTask.TaskStatus.running);
        titleGenTaskMapper.insert(task);
        
        // 异步执行
        executeTitleGenAsync(task.getId(), bookName, expectedCount, task.getMaxAttempts());
        
        // 返回任务信息
        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("status", "running");
        return result;
    }
    
    @Async
    public void executeTitleGenAsync(Long taskId, String bookName, Integer expectedCount, Integer maxAttempts) {
        TitleGenTask task = titleGenTaskMapper.selectById(taskId);
        List<List<LlmService.TitleItem>> allResults = new ArrayList<>();
        
        for (int i = 0; i < maxAttempts; i++) {
            task.setAttemptsMade(i + 1);
            
            try {
                // 调用LLM生成标题列表
                List<LlmService.TitleItem> titles = llmService.generateBookTitles(bookName, expectedCount);
                allResults.add(titles);
                
                // 保存原始结果
                try {
                    task.setRawResults(objectMapper.writeValueAsString(titles));
                } catch (JsonProcessingException e) {
                    log.error("保存原始结果失败", e);
                }
                
                // 检查一致性 (从第2次开始)
                if (i >= 1 && allResults.size() >= 2) {
                    List<LlmService.TitleItem> last = allResults.get(allResults.size() - 1);
                    List<LlmService.TitleItem> prev = allResults.get(allResults.size() - 2);
                    
                    if (isIdentical(last, prev)) {
                        // 完全一致，停止
                        task.setStatus(TitleGenTask.TaskStatus.completed);
                        try {
                            task.setFinalList(objectMapper.writeValueAsString(last));
                        } catch (JsonProcessingException e) {
                            log.error("保存最终结果失败", e);
                        }
                        task.setConsistencyLog("第" + (i + 1) + "次与第" + i + "次完全一致");
                        task.setCompletedAt(LocalDateTime.now());
                        titleGenTaskMapper.updateById(task);
                        return;
                    }
                }
                
            } catch (Exception e) {
                log.error("生成标题失败，第{}次尝试", i + 1, e);
            }
            
            titleGenTaskMapper.updateById(task);
        }
        
        // 未能完全一致，计算最佳推测
        task.setStatus(TitleGenTask.TaskStatus.partial);
        List<LlmService.TitleItem> bestGuess = calculateBestGuess(allResults);
        
        try {
            task.setFinalList(objectMapper.writeValueAsString(bestGuess));
            task.setConsistencyLog("经过" + maxAttempts + "次尝试，未能达到完全一致，使用频率最高的标题");
        } catch (JsonProcessingException e) {
            log.error("保存最佳推测失败", e);
        }
        
        task.setCompletedAt(LocalDateTime.now());
        titleGenTaskMapper.updateById(task);
    }
    
    private boolean isIdentical(List<LlmService.TitleItem> list1, List<LlmService.TitleItem> list2) {
        if (list1.size() != list2.size()) return false;
        
        Set<String> set1 = new HashSet<>();
        for (LlmService.TitleItem item : list1) {
            set1.add(item.getTitle() + "|" + item.getAuthor());
        }
        
        for (LlmService.TitleItem item : list2) {
            if (!set1.contains(item.getTitle() + "|" + item.getAuthor())) {
                return false;
            }
        }
        
        return true;
    }
    
    private List<LlmService.TitleItem> calculateBestGuess(List<List<LlmService.TitleItem>>> allResults) {
        Map<String, Integer> frequency = new HashMap<>();
        Map<String, LlmService.TitleItem> itemMap = new HashMap<>();
        
        for (List<LlmService.TitleItem> list : allResults) {
            for (LlmService.TitleItem item : list) {
                String key = item.getTitle() + "|" + item.getAuthor();
                frequency.put(key, frequency.getOrDefault(key, 0) + 1);
                itemMap.put(key, item);
            }
        }
        
        // 按频率排序，取出现次数最多的
        return frequency.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(50)
            .map(e -> itemMap.get(e.getKey()))
            .toList();
    }
    
    @Override
    public Map<String, Object> getTitleTaskProgress(Long taskId) {
        TitleGenTask task = titleGenTaskMapper.selectById(taskId);
        Map<String, Object> result = new HashMap<>();
        result.put("taskId", task.getId());
        result.put("status", task.getStatus().name());
        result.put("attemptsMade", task.getAttemptsMade());
        result.put("maxAttempts", task.getMaxAttempts());
        
        if (task.getFinalList() != null) {
            try {
                List<LlmService.TitleItem> titles = objectMapper.readValue(
                    task.getFinalList(),
                    new TypeReference<List<LlmService.TitleItem>>() {}
                );
                result.put("titles", titles);
                result.put("count", titles.size());
            } catch (JsonProcessingException e) {
                log.error("解析最终列表失败", e);
            }
        }
        
        return result;
    }
    
    @Override
    public void confirmTitles(Long taskId, List<Map<String, String>> titles) {
        TitleGenTask task = titleGenTaskMapper.selectById(taskId);
        try {
            task.setFinalList(objectMapper.writeValueAsString(titles));
            task.setStatus(TitleGenTask.TaskStatus.completed);
            titleGenTaskMapper.updateById(task);
        } catch (JsonProcessingException e) {
            log.error("确认标题失败", e);
        }
    }
    
    @Override
    public String exportTitlesCsv(Long taskId) {
        TitleGenTask task =.selectById(task titleGenTaskMapperId);
        StringBuilder csv = new StringBuilder("标题,作者,朝代\n");
        
        if (task.getFinalList() != null) {
            try {
                List<LlmService.TitleItem> titles = objectMapper.readValue(
                    task.getFinalList(),
                    new TypeReference<List<LlmService.TitleItem>>() {}
                );
                for (LlmService.TitleItem item : titles) {
                    csv.append(item.getTitle()).append(",")
                       .append(item.getAuthor()).append(",")
                       .append(item.getDynasty()).append("\n");
                }
            } catch (JsonProcessingException e) {
                log.error("导出CSV失败", e);
            }
        }
        
        return csv.toString();
    }
}
