package com.poetry.controller;

import com.poetry.dto.*;
import com.poetry.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 批量任务控制器
 */
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {
    
    private final BatchService batchService;
    
    /**
     * 批量生成诗歌
     */
    @PostMapping("/generate")
    public ResponseEntity<BatchProgressDTO> batchGenerate(@RequestBody BatchGenerateRequest request) {
        BatchProgressDTO result = batchService.batchGenerate(request);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 批量审核诗歌
     */
    @PostMapping("/review")
    public ResponseEntity<BatchProgressDTO> batchReview(@RequestBody BatchReviewRequest request) {
        BatchProgressDTO result = batchService.batchReview(request);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取批量任务进度
     */
    @GetMapping("/task/{id}")
    public ResponseEntity<BatchProgressDTO> getTaskProgress(@PathVariable Long id) {
        BatchProgressDTO progress = batchService.getTaskProgress(id);
        return ResponseEntity.ok(progress);
    }
    
    /**
     * 获取批量任务列表
     */
    @GetMapping("/tasks")
    public ResponseEntity<List<BatchProgressDTO>> listTasks(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        List<BatchProgressDTO> tasks = batchService.listTasks(type, page, size);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * 批量通过
     */
    @PostMapping("/approve")
    public ResponseEntity<Void> batchApprove(@RequestBody List<Long> poemIds) {
        batchService.batchApprove(poemIds);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 批量删除
     */
    @PostMapping("/delete")
    public ResponseEntity<Void> batchDelete(@RequestBody List<Long> poemIds) {
        batchService.batchDelete(poemIds);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 导出审核报告
     */
    @GetMapping("/export/{taskId}")
    public ResponseEntity<String> exportReport(@PathVariable Long taskId) {
        String csv = batchService.exportReport(taskId);
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv")
            .header("Content-Disposition", "attachment; filename=review_report.csv")
            .body(csv);
    }
}
