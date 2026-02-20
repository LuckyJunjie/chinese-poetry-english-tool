package com.poetry.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * LLM 网关请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmRequest {
    
    /**
     * 请求类型
     */
    private LlmRequestType type;
    
    /**
     * 模型提供商
     */
    private String provider;
    
    /**
     * 模型名称
     */
    private String model;
    
    /**
     * 提示词
     */
    private String prompt;
    
    /**
     * 历史消息 (用于对话)
     */
    private List<ChatMessage> messages;
    
    /**
     * 温度参数
     */
    private Double temperature;
    
    /**
     * 最大 token 数
     */
    private Integer maxTokens;
    
    /**
     * 额外参数
     */
    private Map<String, Object> extraParams;
    
    /**
     * 请求类型枚举
     */
    public enum LlmRequestType {
        CHAT,           // 对话
        COMPLETION,     // 补全
        EMBEDDING,      // 向量化
        IMAGE           // 图像生成
    }
    
    /**
     * 聊天消息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessage {
        private String role;      // system, user, assistant
        private String content;
    }
}
