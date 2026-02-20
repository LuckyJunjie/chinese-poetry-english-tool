package com.poetry.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.dto.*;
import com.poetry.llm.LlmGatewayRouter;
import com.poetry.llm.LlmResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM服务实现类 - 使用网关路由
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {
    
    private final ObjectMapper objectMapper;
    private final LlmGatewayRouter gatewayRouter;
    
    // 简单的响应缓存 (生产环境应该用 Redis)
    private final Map<String, CachedResponse> responseCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 24 * 60 * 60 * 1000; // 24小时
    
    @Value("${llm.cache-ttl-hours:24}")
    private int cacheTtlHours;
    
    public LlmServiceImpl(ObjectMapper objectMapper, LlmGatewayRouter gatewayRouter) {
        this.objectMapper = objectMapper;
        this.gatewayRouter = gatewayRouter;
    }
    
    @Override
    public LlmReviewResponse reviewPoem(LlmReviewRequest request) {
        // 检查缓存
        String cacheKey = buildCacheKey("review", request.getContentCn(), request.getTranslation());
        CachedResponse cached = responseCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            log.info("使用缓存的审核结果");
            return cached.getReviewResponse();
        }
        
        // 构建审核提示词
        String prompt = buildReviewPrompt(request);
        
        // 调用LLM网关
        LlmResponse response = gatewayRouter.chat(prompt);
        
        // 解析响应
        LlmReviewResponse result = parseReviewResponse(response.getContent());
        
        // 缓存结果
        responseCache.put(cacheKey, new CachedReviewResponse(result, cacheTtlHours * 60 * 60 * 1000L));
        
        return result;
    }
    
    private String buildReviewPrompt(LlmReviewRequest request) {
        String keywords = request.getKeywords() != null 
            ? String.join(", ", request.getKeywords()) 
            : "无";
        
        return """
            你是一位专业的古诗词翻译评审专家。请对以下诗歌内容进行审核评分。
            
            原文: %s
            
            翻译: %s
            
            拼音: %s
            
            生词: %s
            
            文化小贴士: %s
            
            请从以下维度进行评分:
            1. 翻译准确性 (1-10分)
            2. 翻译流畅度 (1-10分)
            3. 文化贴士质量 (1-10分)
            4. 拼音准确性 (1-10分)
            5. 生词合理性 (1-10分)
            6. 整体吸引力 (1-10分)
            
            请返回JSON格式:
            {
              "overallGrade": "A/B/C/D",
              "translationAccuracy": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "translationFluency": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "culturalTipQuality": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "pinyinAccuracy": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "keywords": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "overall": {"status": "pass/warning/fail", "score": 8, "suggestion": "..."},
              "suggestions": ["建议1", "建议2"]
            }
            """.formatted(
                request.getContentCn(),
                request.getTranslation(),
                request.getPinyinJson() != null ? request.getPinyinJson() : "无",
                keywords,
                request.getCulturalTip() != null ? request.getCulturalTip() : "无"
            );
    }
    
    private LlmReviewResponse parseReviewResponse(String response) {
        try {
            // 尝试提取JSON (处理可能的markdown代码块)
            String jsonStr = response.trim();
            if (jsonStr.startsWith("```json")) {
                jsonStr = jsonStr.substring(7);
            }
            if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.substring(3);
            }
            if (jsonStr.endsWith("```")) {
                jsonStr = jsonStr.substring(0, jsonStr.length() - 3);
            }
            jsonStr = jsonStr.trim();
            
            return objectMapper.readValue(jsonStr, LlmReviewResponse.class);
        } catch (JsonProcessingException e) {
            log.error("解析LLM响应失败: {}", response, e);
            LlmReviewResponse mock = new LlmReviewResponse();
            mock.setOverallGrade("B");
            mock.setSuggestions(List.of("解析响应失败，请重试"));
            return mock;
        }
    }
    
    @Override
    public String optimizeTranslation(String contentCn, String currentTranslation, String style) {
        String prompt = """
            请将以下古诗词翻译优化为更%s的风格:
            
            原文: %s
            
            当前翻译: %s
            
            请直接返回优化后的翻译，不要添加任何说明。
            """.formatted(style, contentCn, currentTranslation);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        return response.isSuccess() ? response.getContent() : "";
    }
    
    @Override
    public String optimizeCulturalTip(String contentCn, String style) {
        String prompt = """
            请为以下古诗词生成一个%s的文化小贴士(20-100词):
            
            原文: %s
            
            请直接返回文化小贴士，不要添加任何说明。
            """.formatted(style, contentCn);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        return response.isSuccess() ? response.getContent() : "";
    }
    
    @Override
    public String generatePinyin(String contentCn) {
        String prompt = """
            请为以下古诗词生成带声调的数字拼音(格式: ni3 hao3):
            
            %s
            
            请返回JSON格式的拼音数组，例如: ["ni3","hao3"]
            """.formatted(contentCn);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        
        if (!response.isSuccess()) {
            return "[]";
        }
        
        try {
            List<String> pinyinList = objectMapper.readValue(response.getContent(), new TypeReference<List<String>>() {});
            return objectMapper.writeValueAsString(pinyinList);
        } catch (JsonProcessingException e) {
            log.error("解析拼音失败", e);
            return "[]";
        }
    }
    
    @Override
    public String generateTranslation(String contentCn, String style) {
        String prompt = """
            请将以下古诗词翻译成英文(%s风格):
            
            %s
            
            请直接返回翻译，不要添加任何说明。
            """.formatted(style, contentCn);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        return response.isSuccess() ? response.getContent() : "";
    }
    
    @Override
    public String generateCulturalTip(String contentCn, String style) {
        return optimizeCulturalTip(contentCn, style);
    }
    
    @Override
    public List<String> extractKeywords(String contentCn, String translation) {
        String prompt = """
            请从以下古诗原文和翻译中提取适合英语学习者的生词(5-10个):
            
            原文: %s
            
            翻译: %s
            
            请返回JSON格式的单词数组。
            """.formatted(contentCn, translation);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        
        if (!response.isSuccess()) {
            return List.of();
        }
        
        try {
            return objectMapper.readValue(response.getContent(), new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            log.error("解析生词失败", e);
            return List.of();
        }
    }
    
    @Override
    public List<TitleItem> generateBookTitles(String bookName, Integer expectedCount) {
        String prompt = """
            请生成《%s》中的诗歌标题列表，包含诗名、作者、朝代。
            
            预期数量: %d
            
            请返回JSON格式的数组，例如:
            [
              {"title": "静夜思", "author": "李白", "dynasty": "唐"},
              {"title": "春晓", "author": "孟浩然", "dynasty": "唐"}
            ]
            """.formatted(bookName, expectedCount != null ? expectedCount : 50);
        
        LlmResponse response = gatewayRouter.chat(prompt);
        
        if (!response.isSuccess()) {
            return List.of();
        }
        
        try {
            return objectMapper.readValue(response.getContent(), new TypeReference<List<TitleItem>>() {});
        } catch (JsonProcessingException e) {
            log.error("解析标题列表失败", e);
            return List.of();
        }
    }
    
    private String buildCacheKey(String... parts) {
        return String.join(":", parts);
    }
    
    /**
     * 缓存的响应
     */
    private static class CachedResponse {
        private final long expireTime;
        
        public CachedResponse(long ttlMs) {
            this.expireTime = System.currentTimeMillis() + ttlMs;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }
    
    private static class CachedReviewResponse extends CachedResponse {
        private final LlmReviewResponse response;
        
        public CachedReviewResponse(LlmReviewResponse response, long ttlMs) {
            super(ttlMs);
            this.response = response;
        }
        
        public LlmReviewResponse getReviewResponse() {
            return response;
        }
    }
}
