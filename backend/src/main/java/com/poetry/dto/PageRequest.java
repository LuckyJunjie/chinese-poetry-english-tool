package com.poetry.dto;

import lombok.Data;

/**
 * 分页请求DTO
 */
@Data
public class PageRequest {
    private Integer page = 1;
    private Integer size = 20;
    private String sortBy;
    private String sortOrder = "desc";
    
    public int getOffset() {
        return (page - 1) * size;
    }
}
