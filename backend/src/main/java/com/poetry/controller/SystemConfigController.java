package com.poetry.controller;

import com.poetry.mapper.SystemConfigMapper;
import com.poetry.model.SystemConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class SystemConfigController {
    
    private final SystemConfigMapper configMapper;
    
    /**
     * 获取所有配置
     */
    @GetMapping
    public ResponseEntity<List<SystemConfig>> getAllConfig() {
        return ResponseEntity.ok(configMapper.selectList(null));
    }
    
    /**
     * 获取配置
     */
    @GetMapping("/{key}")
    public ResponseEntity<SystemConfig> getConfig(@PathVariable String key) {
        SystemConfig config = configMapper.selectByMap(Map.of("config_key", key))
            .stream().findFirst().orElse(null);
        return ResponseEntity.ok(config);
    }
    
    /**
     * 更新配置
     */
    @PutMapping("/{key}")
    public ResponseEntity<Void> updateConfig(@PathVariable String key, @RequestBody Map<String, String> body) {
        SystemConfig config = configMapper.selectByMap(Map.of("config_key", key))
            .stream().findFirst().orElse(null);
        
        if (config != null) {
            config.setConfigValue(body.get("value"));
            configMapper.updateById(config);
        }
        return ResponseEntity.ok().build();
    }
}
