package com.poetry.llm;

/**
 * LLM 网关接口
 * 支持多种 LLM 提供商
 */
public interface LlmGateway {
    
    /**
     * 聊天完成
     */
    LlmResponse chat(LlmRequest request);
    
    /**
     * 文本补全
     */
    LlmResponse completion(LlmRequest request);
    
    /**
     * 获取向量嵌入
     */
    double[] embedding(LlmRequest request);
    
    /**
     * 检查服务是否可用
     */
    boolean isAvailable();
    
    /**
     * 获取提供商名称
     */
    String getProviderName();
}
