package com.poetry.llm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM 网关路由器
 * 根据配置将请求路由到不同的 LLM 提供商
 */
@Slf4j
@Component
public class LlmGatewayRouter {
    
    private final Map<String, LlmGateway> gateways = new ConcurrentHashMap<>();
    
    @Value("${llm.default-provider:openai}")
    private String defaultProvider;
    
    @Autowired
    public LlmGatewayRouter(List<LlmGateway> gatewayList) {
        // 注册所有可用的网关
        for (LlmGateway gateway : gatewayList) {
            gateways.put(gateway.getProviderName().toLowerCase(), gateway);
            log.info("注册 LLM 网关: {}", gateway.getProviderName());
        }
    }
    
    /**
     * 发送聊天请求
     */
    public LlmResponse chat(String prompt) {
        return chat(prompt, null, null, null);
    }
    
    /**
     * 发送聊天请求 (带历史)
     */
    public LlmResponse chat(String prompt, List<LlmRequest.ChatMessage> history) {
        return chat(prompt, history, null, null);
    }
    
    /**
     * 发送聊天请求 (完整参数)
     */
    public LlmResponse chat(String prompt, List<LlmRequest.ChatMessage> history, String provider, Double temperature) {
        LlmRequest request = LlmRequest.builder()
            .type(LlmRequest.LlmRequestType.CHAT)
            .provider(provider)
            .prompt(prompt)
            .messages(history)
            .temperature(temperature)
            .build();
        
        return route(request).chat(request);
    }
    
    /**
     * 发送补全请求
     */
    public LlmResponse completion(String prompt) {
        return completion(prompt, null, null);
    }
    
    /**
     * 发送补全请求 (完整参数)
     */
    public LlmResponse completion(String prompt, String provider, Double temperature) {
        LlmRequest request = LlmRequest.builder()
            .type(LlmRequest.LlmRequestType.COMPLETION)
            .provider(provider)
            .prompt(prompt)
            .temperature(temperature)
            .build();
        
        return route(request).completion(request);
    }
    
    /**
     * 获取文本嵌入
     */
    public double[] embedding(String text) {
        return embedding(text, null);
    }
    
    /**
     * 获取文本嵌入 (指定提供商)
     */
    public double[] embedding(String text, String provider) {
        LlmRequest request = LlmRequest.builder()
            .type(LlmRequest.LlmRequestType.EMBEDDING)
            .provider(provider)
            .prompt(text)
            .build();
        
        return route(request).embedding(request);
    }
    
    /**
     * 路由到正确的网关
     */
    private LlmGateway route(LlmRequest request) {
        String provider = request.getProvider();
        if (provider == null || provider.isBlank()) {
            provider = defaultProvider;
        }
        
        LlmGateway gateway = gateways.get(provider.toLowerCase());
        
        if (gateway == null) {
            log.warn("未找到提供商: {}, 使用默认: {}", provider, defaultProvider);
            gateway = gateways.get(defaultProvider.toLowerCase());
        }
        
        if (gateway == null) {
            throw new RuntimeException("没有可用的 LLM 网关");
        }
        
        return gateway;
    }
    
    /**
     * 检查默认提供商是否可用
     */
    public boolean isDefaultProviderAvailable() {
        LlmGateway gateway = gateways.get(defaultProvider.toLowerCase());
        return gateway != null && gateway.isAvailable();
    }
    
    /**
     * 获取默认提供商名称
     */
    public String getDefaultProviderName() {
        return defaultProvider;
    }
    
    /**
     * 获取所有可用的提供商
     */
    public Map<String, Boolean> getAvailableProviders() {
        Map<String, Boolean> result = new ConcurrentHashMap<>();
        gateways.forEach((name, gateway) -> result.put(name, gateway.isAvailable()));
        return result;
    }
}
