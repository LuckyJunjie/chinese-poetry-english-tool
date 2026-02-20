package com.poetry.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * OpenAI LLM 网关实现
 */
@Slf4j
@Component
public class OpenAIGateway implements LlmGateway {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${llm.openai.api-key:}")
    private String apiKey;
    
    @Value("${llm.openai.base-url:https://api.openai.com}")
    private String baseUrl;
    
    @Value("${llm.openai.model:gpt-4}")
    private String defaultModel;
    
    @Value("${llm.openai.temperature:0.7}")
    private double defaultTemperature;
    
    @Value("${llm.openai.max-tokens:2000}")
    private int defaultMaxTokens;
    
    public OpenAIGateway() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public LlmResponse chat(LlmRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            String url = baseUrl + "/v1/chat/completions";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            // 构建请求体
            Map<String, Object> body = new HashMap<>();
            body.put("model", request.getModel() != null ? request.getModel() : defaultModel);
            body.put("temperature", request.getTemperature() != null ? request.getTemperature() : defaultTemperature);
            body.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : defaultMaxTokens);
            
            // 构建消息
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 如果有历史消息，添加到请求中
            if (request.getMessages() != null && !request.getMessages().isEmpty()) {
                for (LlmRequest.ChatMessage msg : request.getMessages()) {
                    messages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
                }
            }
            
            // 如果有提示词，作为最后一条消息添加
            if (request.getPrompt() != null && !request.getPrompt().isEmpty()) {
                messages.add(Map.of("role", "user", "content", request.getPrompt()));
            }
            
            body.put("messages", messages);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            return parseChatResponse(response.getBody(), responseTime);
            
        } catch (Exception e) {
            log.error("OpenAI API 调用失败", e);
            return LlmResponse.error("API调用失败: " + e.getMessage());
        }
    }
    
    @Override
    public LlmResponse completion(LlmRequest request) {
        long startTime = System.currentTimeMillis();
        
        try {
            String url = baseUrl + "/v1/completions";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> body = new HashMap<>();
            body.put("model", request.getModel() != null ? request.getModel() : defaultModel);
            body.put("prompt", request.getPrompt());
            body.put("temperature", request.getTemperature() != null ? request.getTemperature() : defaultTemperature);
            body.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : defaultMaxTokens);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            long responseTime = System.currentTimeMillis() - startTime;
            
            return parseCompletionResponse(response.getBody(), responseTime);
            
        } catch (Exception e) {
            log.error("OpenAI API 调用失败", e);
            return LlmResponse.error("API调用失败: " + e.getMessage());
        }
    }
    
    @Override
    public double[] embedding(LlmRequest request) {
        try {
            String url = baseUrl + "/v1/embeddings";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> body = Map.of(
                "model", "text-embedding-ada-002",
                "input", request.getPrompt()
            );
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode data = root.get("data");
            if (data != null && data.isArray() && data.size() > 0) {
                JsonNode embedding = data.get(0).get("embedding");
                double[] result = new double[embedding.size()];
                for (int i = 0; i < embedding.size(); i++) {
                    result[i] = embedding.get(i).asDouble();
                }
                return result;
            }
            
            return new double[0];
            
        } catch (Exception e) {
            log.error("Embedding 生成失败", e);
            return new double[0];
        }
    }
    
    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isBlank();
    }
    
    @Override
    public String getProviderName() {
        return "OpenAI";
    }
    
    private LlmResponse parseChatResponse(String responseBody, long responseTime) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            
            // 检查错误
            if (root.has("error")) {
                String errorMessage = root.get("error").get("message").asText();
                return LlmResponse.error(errorMessage);
            }
            
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).get("message").get("content").asText();
                
                // 提取 token 使用情况
                int promptTokens = 0;
                int completionTokens = 0;
                int totalTokens = 0;
                
                JsonNode usage = root.get("usage");
                if (usage != null) {
                    promptTokens = usage.get("prompt_tokens").asInt(0);
                    completionTokens = usage.get("completion_tokens").asInt(0);
                    totalTokens = usage.get("total_tokens").asInt(0);
                }
                
                return LlmResponse.builder()
                    .success(true)
                    .content(content)
                    .promptTokens(promptTokens)
                    .completionTokens(completionTokens)
                    .totalTokens(totalTokens)
                    .model(root.get("model").asText())
                    .finishReason(choices.get(0).get("finish_reason").asText())
                    .responseTimeMs(responseTime)
                    .build();
            }
            
            return LlmResponse.error("No response content");
            
        } catch (Exception e) {
            log.error("解析响应失败", e);
            return LlmResponse.error("解析响应失败: " + e.getMessage());
        }
    }
    
    private LlmResponse parseCompletionResponse(String responseBody, long responseTime) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            
            if (root.has("error")) {
                String errorMessage = root.get("error").get("message").asText();
                return LlmResponse.error(errorMessage);
            }
            
            JsonNode choices = root.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).get("text").asText();
                
                JsonNode usage = root.get("usage");
                int totalTokens = usage != null ? usage.get("total_tokens").asInt(0) : 0;
                
                return LlmResponse.builder()
                    .success(true)
                    .content(content)
                    .totalTokens(totalTokens)
                    .model(root.get("model").asText())
                    .finishReason(choices.get(0).get("finish_reason").asText())
                    .responseTimeMs(responseTime)
                    .build();
            }
            
            return LlmResponse.error("No response content");
            
        } catch (Exception e) {
            log.error("解析响应失败", e);
            return LlmResponse.error("解析响应失败: " + e.getMessage());
        }
    }
}
