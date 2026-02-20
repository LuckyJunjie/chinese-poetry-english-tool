package com.poetry.service;

import com.poetry.dto.LlmReviewRequest;
import com.poetry.dto.LlmReviewResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LLM服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class LlmServiceTest {
    
    @InjectMocks
    private LlmServiceImpl llmService;
    
    @Test
    void reviewPoem_shouldReturnMockResponse() {
        // Arrange
        LlmReviewRequest request = new LlmReviewRequest();
        request.setContentCn("床前明月光");
        request.setTranslation("Bright moonlight before my bed");
        request.setKeywords(List.of("moonlight", "bed"));
        request.setCulturalTip("这首诗描写了诗人在月光下的思乡之情");
        
        // Act
        LlmReviewResponse result = llmService.reviewPoem(request);
        
        // Assert
        assertNotNull(result);
        assertNotNull(result.getOverallGrade());
        assertTrue(result.getOverallGrade().matches("[ABCD]"));
    }
    
    @Test
    void generatePinyin_shouldReturnPinyinArray() {
        // Arrange
        String content = "床前明月光";
        
        // Act
        String result = llmService.generatePinyin(content);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("["));
    }
    
    @Test
    void generateTranslation_shouldReturnTranslation() {
        // Arrange
        String content = "床前明月光";
        
        // Act
        String result = llmService.generateTranslation(content, "fluent");
        
        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }
    
    @Test
    void extractKeywords_shouldReturnKeywordList() {
        // Arrange
        String content = "床前明月光";
        String translation = "Bright moonlight before my bed";
        
        // Act
        var result = llmService.extractKeywords(content, translation);
        
        // Assert
        assertNotNull(result);
    }
}
