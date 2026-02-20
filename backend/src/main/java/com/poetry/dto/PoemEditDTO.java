package com.poetry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 诗歌编辑DTO
 */
@Data
public class PoemEditDTO {
    
    @NotBlank(message = "中文标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200")
    private String titleCn;
    
    @Size(max = 200, message = "英文标题长度不能超过200")
    private String titleEn;
    
    @Size(max = 100, message = "诗人名称长度不能超过100")
    private String author;
    
    @Size(max = 50, message = "朝代长度不能超过50")
    private String dynasty;
    
    @NotBlank(message = "中文原文不能为空")
    private String contentCn;
    
    private String pinyinJson;
    private String translationDraft;
    private String translationPublished;
    
    private List<String> keywords;
    
    @Size(max = 1000, message = "文化贴士长度不能超过1000")
    private String culturalTip;
    
    private String audioUrl;
    private String imageUrl;
    
    @Size(min = 1, max = 5, message = "难度必须在1-5之间")
    private Integer difficulty;
    
    private Boolean isFree;
    
    private List<Long> tagIds;
}
