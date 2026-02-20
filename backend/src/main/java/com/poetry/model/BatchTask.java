package com.poetry.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 批量任务实体类
 */
@Data
@TableName("batch_tasks")
public class BatchTask {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private TaskType type;          // 任务类型
    private TaskStatus status;      // 任务状态
    private Integer total;           // 总数
    private Integer completed;       // 已完成
    private Integer failed;          // 失败数
    
    private String createdBy;        // 创建人
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    
    // 任务配置(JSON)
    private String configJson;
    
    // 任务结果(JSON)
    private String resultJson;
    
    /**
     * 任务类型
     */
    public enum TaskType {
        generate,   // 批量生成
        review      // 批量审核
    }
    
    /**
     * 任务状态
     */
    public enum TaskStatus {
        pending,    // 待执行
        running,    // 执行中
        completed,  // 已完成
        failed      // 失败
    }
}
