package com.poetry.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 书籍标题生成任务实体类
 */
@Data
@TableName("title_gen_tasks")
public class TitleGenTask {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String bookName;         // 书籍名称
    private Integer expectedCount;   // 预期数量
    private TaskStatus status;       // 任务状态
    private Integer maxAttempts;    // 最大尝试次数
    private Integer attemptsMade;   // 已尝试次数
    
    // 生成结果
    private String finalList;        // 最终列表(JSON)
    private String rawResults;       // 原始结果(JSON数组)
    private String consistencyLog;   // 一致性日志
    
    private String createdBy;        // 创建人
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    
    /**
     * 任务状态
     */
    public enum TaskStatus {
        pending,       // 待执行
        running,       // 执行中
        completed,     // 已完成(完全一致)
        partial,       // 部分一致(需人工确认)
        failed         // 失败
    }
}
