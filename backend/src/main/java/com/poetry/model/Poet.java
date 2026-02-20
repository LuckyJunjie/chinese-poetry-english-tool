package com.poetry.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 诗人实体类
 */
@Data
@TableName("poets")
public class Poet {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;        // 诗人姓名
    private String dynasty;     // 朝代
    private String bio;         // 简介
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
