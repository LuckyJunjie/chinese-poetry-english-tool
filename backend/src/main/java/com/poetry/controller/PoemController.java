package com.poetry.controller;

import com.poetry.dto.*;
import com.poetry.model.Poem;
import com.poetry.service.PoemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 诗歌控制器
 */
@RestController
@RequestMapping("/api/poems")
@RequiredArgsConstructor
public class PoemController {
    
    private final PoemService poemService;
    
    /**
     * 获取诗歌列表（分页）
     */
    @GetMapping
    public ResponseEntity<PageResponse<Poem>> listPoems(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        PageResponse<Poem> result = poemService.listPoems(status, tagId, page, size);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取诗歌详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Poem> getPoem(@PathVariable Long id) {
        Poem poem = poemService.getPoemById(id);
        return ResponseEntity.ok(poem);
    }
    
    /**
     * 创建诗歌
     */
    @PostMapping
    public ResponseEntity<Poem> createPoem(@Valid @RequestBody PoemEditDTO dto) {
        Poem poem = poemService.createPoem(dto);
        return ResponseEntity.ok(poem);
    }
    
    /**
     * 更新诗歌
     */
    @PutMapping("/{id}")
    public ResponseEntity<Poem> updatePoem(@PathVariable Long id, @Valid @RequestBody PoemEditDTO dto) {
        Poem poem = poemService.updatePoem(id, dto);
        return ResponseEntity.ok(poem);
    }
    
    /**
     * 删除诗歌
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoem(@PathVariable Long id) {
        poemService.deletePoem(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 提交审核
     */
    @PostMapping("/{id}/review")
    public ResponseEntity<LlmReviewResponse> submitForReview(@PathVariable Long id) {
        LlmReviewResponse response = poemService.submitForReview(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 一键优化
     */
    @PostMapping("/{id}/optimize")
    public ResponseEntity<Poem> optimizePoem(@PathVariable Long id, @RequestParam String field) {
        Poem poem = poemService.optimizePoem(id, field);
        return ResponseEntity.ok(poem);
    }
    
    /**
     * 发布诗歌
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<Void> publishPoem(@PathVariable Long id) {
        poemService.publishPoem(id);
        return ResponseEntity.ok().build();
    }
    
    /**
     * AI生成拼音
     */
    @PostMapping("/generate-pinyin")
    public ResponseEntity<String> generatePinyin(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String pinyin = poemService.generatePinyin(content);
        return ResponseEntity.ok(pinyin);
    }
    
    /**
     * AI生成翻译
     */
    @PostMapping("/generate-translation")
    public ResponseEntity<String> generateTranslation(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String style = request.getOrDefault("style", "fluent");
        String translation = poemService.generateTranslation(content, style);
        return ResponseEntity.ok(translation);
    }
    
    /**
     * AI生成文化小贴士
     */
    @PostMapping("/generate-tip")
    public ResponseEntity<String> generateCulturalTip(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String style = request.getOrDefault("style", "friendly");
        String tip = poemService.generateCulturalTip(content, style);
        return ResponseEntity.ok(tip);
    }
    
    /**
     * AI提取生词
     */
    @PostMapping("/extract-keywords")
    public ResponseEntity<List<String>> extractKeywords(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        String translation = request.get("translation");
        List<String> keywords = poemService.extractKeywords(content, translation);
        return ResponseEntity.ok(keywords);
    }
}
