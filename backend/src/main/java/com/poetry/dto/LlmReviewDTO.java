package com.poetry.dto;

import lombok.Data;
import java.util.List;

/**
 * LLM审核请求DTO
 */
@Data
public class LlmReviewRequest {
    private Long poemId;
    private String contentCn;
    private String translation;
    private String pinyinJson;
    private List<String> keywords;
    private String culturalTip;
}

/**
 * LLM审核响应DTO
 */
@Data
public class LlmReviewResponse {
    private String overallGrade;        // A/B/C/D
    private TranslationReview translationAccuracy;
    private TranslationReview translationFluency;
    private ReviewResult culturalTipQuality;
    private ReviewResult pinyinAccuracy;
    public class ReviewResult {
        private String status;          // pass/warning/fail
        private String suggestion;
    }
    private TranslationReview translationAccuracy;
    private List<String> suggestions;
    private String optimizedTranslation;
    private String optimizedCulturalTip;
}

/**
 * 翻译审核结果
 */
@Data
class TranslationReview {
    private String status;
    private Integer score;              // 1-10
    private String suggestion;
}
