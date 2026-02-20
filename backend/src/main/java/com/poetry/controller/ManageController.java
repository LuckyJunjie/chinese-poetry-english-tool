package com.poetry.controller;

import com.poetry.dto.PageResponse;
import com.poetry.model.*;
import com.poetry.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 诗人和标签管理控制器
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ManageController {
    
    private final PoetService poetService;
    private final TagService tagService;
    
    // ========== 诗人管理 ==========
    
    @GetMapping("/poets")
    public ResponseEntity<List<Poet>> listPoets() {
        List<Poet> poets = poetService.listPoetsWithCount();
        return ResponseEntity.ok(poets);
    }
    
    @GetMapping("/poets/{id}")
    public ResponseEntity<Poet> getPoet(@PathVariable Long id) {
        Poet poet = poetService.getPoetById(id);
        return ResponseEntity.ok(poet);
    }
    
    @PostMapping("/poets")
    public ResponseEntity<Poet> createPoet(@RequestBody Poet poet) {
        Poet created = poetService.createPoet(poet);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/poets/{id}")
    public ResponseEntity<Poet> updatePoet(@PathVariable Long id, @RequestBody Poet poet) {
        Poet updated = poetService.updatePoet(id, poet);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/poets/{id}")
    public ResponseEntity<Void> deletePoet(@PathVariable Long id) {
        poetService.deletePoem(id);
        return ResponseEntity.ok().build();
    }
    
    // ========== 标签管理 ==========
    
    @GetMapping("/tags")
    public ResponseEntity<List<Tag>> listTags() {
        List<Tag> tags = tagService.list();
        return ResponseEntity.ok(tags);
    }
    
    @GetMapping("/tags/{id}")
    public ResponseEntity<Tag> getTag(@PathVariable Long id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tag);
    }
    
    @PostMapping("/tags")
    public ResponseEntity<Tag> createTag(@RequestBody Tag tag) {
        Tag created = tagService.createTag(tag);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/tags/{id}")
    public ResponseEntity<Tag> updateTag(@PathVariable Long id, @RequestBody Tag tag) {
        Tag updated = tagService.updateTag(id, tag);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/tags/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.ok().build();
    }
}
