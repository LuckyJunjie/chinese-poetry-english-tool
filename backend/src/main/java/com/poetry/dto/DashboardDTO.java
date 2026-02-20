package com.poetry.dto;

import lombok.Data;

/**
 * 仪表盘数据DTO
 */
@Data
public class DashboardDTO {
    private Long totalPoems;
    private Long publishedPoems;
    private Long draftPoems;
    private Long pendingReviewPoems;
    private Integer recent7DaysCount;
    private Long pendingTasks;
    private Long runningBatchTasks;
}
