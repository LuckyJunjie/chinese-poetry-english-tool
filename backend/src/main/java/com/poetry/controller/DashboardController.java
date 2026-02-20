package com.poetry.controller;

import com.poetry.dto.*;
import com.poetry.service.PoemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    
    private final PoemService poemService;
    
    /**
     * 获取仪表盘数据
     */
    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard() {
        DashboardDTO dashboard = poemService.getDashboard();
        return ResponseEntity.ok(dashboard);
    }
    
    /**
     * 获取最近更新的诗歌
     */
    @GetMapping("/recent")
    public ResponseEntity<List<Poem>> getRecentPoems(@RequestParam(defaultValue = "10") Integer limit) {
        // TODO: 实现查询最近更新的诗歌
        return ResponseEntity.ok(List.of());
    }
}
