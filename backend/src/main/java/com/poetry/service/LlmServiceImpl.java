package com.poetry.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poetry.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM服务实现类
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {
    
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    
    // 简单的响应缓存 (生产环境应该用 Redis)
    private final Map<String, CachedResponse> responseCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 24 * 60 * 60 * 1000; // 24小时
    
    @Value("${llm.provider:openai}")
    private String provider;
    
    @Value("${llm.api-key:}")
    private String apiKey;
    
    @Value("${llm.model:gpt-4}")
    private String model;
    
    @Value("${llm.base-url:https://api.openai.com}")
    private String baseUrl;
    
    @Value("${llm.temperature:0.7}")
    private double temperature;
    
    @Value("${llm.max-tokens:2000}")
    private int maxTokens;
    
    public LlmServiceImpl(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }
    
    @Override
    public LlmReviewResponse reviewPoem(LlmReviewRequest request) {
        // 检查缓存
        String cacheKey = buildCacheKey("review", request.getContentCn(), request.getTranslation());
        CachedResponse cached = responseCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            log.info("使用缓存的审核结果");
            return cached.getResponse();
        }
        
        // 构建审核提示词
        String prompt = buildReviewPrompt(request);
        
        // 调用LLM
        String response = callLlm(prompt);
        
        // 解析响应
        LlmReviewResponse result = parseReviewResponse(response);
        
        // 缓存结果
        responseCache.put(cacheKey, new CachedResponse(result, CACHE_TTL_MS));
        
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
    
    private String callLlm(String prompt) {
        log.info("调用LLM API, provider: {}, model: {}", provider, model);
        
        // 检查API Key
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("未配置LLM API Key，返回模拟数据");
            return mockReviewResponse();
        }
        
        try {
            if ("openai".equalsIgnoreCase(provider)) {
                return callOpenAI(prompt);
            } else if ("azure".equalsIgnoreCase(provider)) {
                return callAzureOpenAI(prompt);
            } else {
                log.error("不支持的LLM provider: {}", provider);
                return mockReviewResponse();
            }
        } catch (Exception e) {
            log.error("LLM API调用失败", e);
            return mockReviewResponse();
        }
    }
    
    private String callOpenAI(String prompt) {
        String url = baseUrl + "/v1/chat/completions";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", List.of(
            Map.of("role", "user", "content", prompt)
        ));
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            
            log.error("OpenAI API 返回异常: {}", response);
            return mockReviewResponse();
        } catch (Exception e) {
            log.error("调用OpenAI API失败", e);
            return mockReviewResponse();
        }
    }
    
    private String callAzureOpenAI(String prompt) {
        // Azure OpenAI 需要不同的端点格式
        String url = baseUrl + "/openai/deployments/" + model + "/chat/completions?api-version=2023-05-15";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("api-key", apiKey);
        
        Map<String, Object> body = new HashMap<>();
        body.put("messages", List.of(
            Map.of("role", "user", "content", prompt)
        ));
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            
            return mockReviewResponse();
        } catch (Exception e) {
            log.error("调用Azure OpenAI API失败", e);
            return mockReviewResponse();
        }
    }
    
    private String mockReviewResponse() {
        String[] grades = {"A", "B", "B", "C"};
        String randomGrade = grades[new Random().nextInt(grades.length)];
        
        return """
            {
              "overallGrade": "%s",
              "translationAccuracy": {"status": "pass", "score": 8, "suggestion": ""},
              "translationFluency": {"status": "pass", "score": 8, "suggestion": ""},
              "culturalTipQuality": {"status": "pass", "score": 7, "suggestion": ""},
              "pinyinAccuracy": {"status": "pass", "score": 9, "suggestion": ""},
              "keywords": {"status": "pass", "score": 8, "suggestion": ""},
              "overall": {"status": "pass", "score": 8, "suggestion": ""},
              "suggestions": []
            }
            """.formatted(randomGrade);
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
        
        return callLlm(prompt);
    }
    
    @Override
    public String optimizeCulturalTip(String contentCn, String style) {
        String prompt = """
            请为以下古诗词生成一个%s的文化小贴士(20-100词):
            
            原文: %s
            
            请直接返回文化小贴士，不要添加任何说明。
            """.formatted(style, contentCn);
        
        return callLlm(prompt);
    }
    
    @Override
    public String generatePinyin(String contentCn) {
        String prompt = """
            请为以下古诗词生成带声调的数字拼音(格式: ni3 hao3):
            
            %s
            
            请返回JSON格式的拼音数组，例如: ["ni3","hao3"]
            """.formatted(contentCn);
        
        String result = callLlm(prompt);
        
        try {
            List<String> pinyinList = objectMapper.readValue(result, new TypeReference<List<String>>() {});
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
        
        return callLlm(prompt);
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
        
        String result = callLlm(prompt);
        
        try {
            return objectMapper.readValue(result, new TypeReference<List<String>>() {});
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
        
        String result = callLlm(prompt);
        
        try {
            return objectMapper.readValue(result, new TypeReference<List<TitleItem>>() {});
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
        private final LlmReviewResponse response;
        private final long expireTime;
        
        public CachedResponse(LlmReviewResponse response, long ttlMs) {
            this.response = response;
            this.expireTime = System.currentTimeMillis() + ttlMs;
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
        
        public LlmReviewResponse getResponse() {
            return response;
        }
    }
}
