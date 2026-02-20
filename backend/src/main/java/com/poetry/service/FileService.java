package com.poetry.service;

import com.poetry.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件服务
 */
@Slf4j
@Service
public class FileService {
    
    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;
    
    @Value("${file.max-size:10MB}")
    private String maxSize;
    
    /**
     * 上传图片
     */
    public String uploadImage(MultipartFile file) {
        return uploadFile(file, "images");
    }
    
    /**
     * 上传音频
     */
    public String uploadAudio(MultipartFile file) {
        return uploadFile(file, "audio");
    }
    
    /**
     * 上传文件
     */
    private String uploadFile(MultipartFile file, String subDir) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        // 检查文件大小
        long maxSizeBytes = parseMaxSize(maxSize);
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessException("文件大小超过限制: " + maxSize);
        }
        
        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 生成唯一文件名
        String filename = UUID.randomUUID().toString() + extension;
        Path dirPath = Paths.get(uploadDir, subDir);
        
        try {
            // 创建目录
            Files.createDirectories(dirPath);
            
            // 保存文件
            Path filePath = dirPath.resolve(filename);
            Files.write(filePath, file.getBytes());
            
            log.info("文件上传成功: {}", filePath);
            return "/uploads/" + subDir + "/" + filename;
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败");
        }
    }
    
    /**
     * 解析文件大小限制
     */
    private long parseMaxSize(String maxSize) {
        if (maxSize.endsWith("MB")) {
            return Long.parseLong(maxSize.substring(0, maxSize.length() - 2)) * 1024 * 1024;
        } else if (maxSize.endsWith("KB")) {
            return Long.parseLong(maxSize.substring(0, maxSize.length() - 2)) * 1024;
        }
        return 10 * 1024 * 1024; // 默认 10MB
    }
}
