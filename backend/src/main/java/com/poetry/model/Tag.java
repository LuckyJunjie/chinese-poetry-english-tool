package com.poetry.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 标签实体类
 */
@Data
@TableName("tags")
public class Tag {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String nameCn;      // 中文名称
    private String nameEn;      // 英文名称
    private String color;       // 颜色(hex)
    private String icon;        // 图标
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
