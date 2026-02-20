package com.poetry.controller;

import com.poetry.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 书籍目录生成控制器
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    
    private final BookService bookService;
    
    /**
     * 生成书籍目录
     */
    @PostMapping("/titles")
    public ResponseEntity<Map<String, Object>> generateBookTitles(@RequestBody Map<String, Object> request) {
        String bookName = (String) request.get("bookName");
        Integer expectedCount = (Integer) request.get("expectedCount");
        Integer maxAttempts = (Integer) request.getOrDefault("maxAttempts", 3);
        
        Map<String, Object> result = bookService.generateBookTitles(bookName, expectedCount, maxAttempts);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取生成任务进度
     */
    @GetMapping("/titles/task/{taskId}")
    public ResponseEntity<Map<String, Object>> getTitleTaskProgress(@PathVariable Long taskId) {
        Map<String, Object> progress = bookService.getTitleTaskProgress(taskId);
        return ResponseEntity.ok(progress);
    }
    
    /**
     * 确认标题列表(用于批量生成)
     */
    @PostMapping("/titles/{taskId}/confirm")
    public ResponseEntity<Void> confirmTitles(@PathVariable Long taskId, @RequestBody List<Map<String, String>> titles) {
        bookService.confirmTitles(taskId, titles);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 导出标题列表CSV
     */
    @GetMapping("/titles/export/{taskId}")
    public ResponseEntity<String> exportTitles(@PathVariable Long taskId) {
        String csv = bookService.exportTitlesCsv(taskId);
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv")
            .header("Content-Disposition", "attachment; filename=titles.csv")
            .body(csv);
    }
}
