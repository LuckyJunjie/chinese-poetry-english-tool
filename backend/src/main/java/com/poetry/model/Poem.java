package com.poetry.model;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 诗歌实体类
 */
@Data
@TableName("poems")
public class Poem {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String titleCn;          // 中文标题
    private String titleEn;           // 英文标题
    private String author;            // 诗人
    private String dynasty;           // 朝代
    private String contentCn;         // 中文原文
    private String pinyinJson;        // 拼音(JSON格式)
    private String translationDraft;  // 翻译草稿
    private String translationPublished; // 发布版翻译
    private String keywords;          // 生词(JSON数组)
    private String culturalTip;       // 文化小贴士
    private String audioUrl;          // 音频URL
    private String imageUrl;           // 图片URL
    
    @TableField("status")
    private PoemStatus status;       // 状态
    
    private Integer difficulty;       // 难度星级(1-5)
    private Boolean isFree;            // 是否免费
    
    // LLM审核相关
    private String llmReviewReport;   // 审核报告(JSON)
    private LlmReviewStatus llmReviewStatus; // 审核状态
    private LocalDateTime llmReviewedAt; // 审核时间
    
    private Long batchTaskId;         // 关联批量任务
    
    // 标签ID (多对多关联，使用JSON存储)
    private String tagIds;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 诗歌状态枚举
     */
    public enum PoemStatus {
        draft,           // 草稿
        pending_review,  // 待审核
        reviewed,        // 已审核
        published        // 已发布
    }
    
    /**
     * LLM审核状态
     */
    public enum LlmReviewStatus {
        pending,  // 待审核
        passed,   // 通过
        warning,  // 有建议
        failed    // 未通过
    }
}
