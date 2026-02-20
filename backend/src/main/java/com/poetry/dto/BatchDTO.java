package com.poetry.dto;

import lombok.Data;
import java.util.List;

/**
 * 批量生成请求DTO
 */
@Data
public class BatchGenerateRequest {
    private List<String> titles;          // 标题列表
    private String defaultAuthor;         // 默认诗人
    private String defaultDynasty;        // 默认朝代
    private List<Long> defaultTagIds;     // 默认标签
    private Boolean autoSubmitReview;     // 是否自动提交审核
    private Boolean defaultIsFree;        // 默认是否免费
}

/**
 * 批量生成诗歌项DTO
 */
@Data
public class BatchPoemItem {
    private String title;
    private String author;
    private String dynasty;
    private String contentCn;
    private String pinyinJson;
    private String translation;
    private List<String> keywords;
    private String culturalTip;
    private String status;                // success/failed
    private String errorMessage;
}

/**
 * 批量审核请求DTO
 */
@Data
public class BatchReviewRequest {
    private List<Long> poemIds;
    private Integer concurrentLimit;      // 并发数
}

/**
 * 批量任务进度DTO
 */
@Data
public class BatchProgressDTO {
    private Long taskId;
    private String status;
    private Integer total;
    private Integer completed;
    private Integer failed;
    private List<BatchPoemItem> results;
}
