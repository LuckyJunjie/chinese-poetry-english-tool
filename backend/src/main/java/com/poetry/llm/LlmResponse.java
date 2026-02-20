package com.poetry.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * LLM 网关响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmResponse {
    
    /**
     * 是否成功
     */
    private boolean success;
    
    /**
     * 错误信息
     */
    private String error;
    
    /**
     * 响应内容
     */
    private String content;
    
    /**
     * 消耗的 token 数
     */
    private int promptTokens;
    private int completionTokens;
    private int totalTokens;
    
    /**
     * 响应Choices (用于Chat API)
     */
    private List<Choice> choices;
    
    /**
     * 使用的模型
     */
    private String model;
    
    /**
     * 完成原因
     */
    private String finishReason;
    
    /**
     * 响应时间 (毫秒)
     */
    private long responseTimeMs;
    
    /**
     * 额外信息
     */
    private Map<String, Object> extraInfo;
    
    /**
     * Choice 项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Choice {
        private int index;
        private String message;
        private String finishReason;
    }
    
    /**
     * 成功响应
     */
    public static LlmResponse success(String content) {
        return LlmResponse.builder()
            .success(true)
            .content(content)
            .build();
    }
    
    /**
     * 成功响应 (带完整信息)
     */
    public static LlmResponse success(String content, int promptTokens, int completionTokens, int totalTokens) {
        return LlmResponse.builder()
            .success(true)
            .content(content)
            .promptTokens(promptTokens)
            .completionTokens(completionTokens)
            .totalTokens(totalTokens)
            .build();
    }
    
    /**
     * 失败响应
     */
    public static LlmResponse error(String errorMessage) {
        return LlmResponse.builder()
            .success(false)
            .error(errorMessage)
            .build();
    }
}
