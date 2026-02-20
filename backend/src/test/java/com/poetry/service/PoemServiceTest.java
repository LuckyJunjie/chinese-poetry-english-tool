package com.poetry.service;

import com.poetry.dto.PoemEditDTO;
import com.poetry.model.Poem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 诗歌服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class PoemServiceTest {
    
    @Mock
    private PoemMapper poemMapper;
    
    @Mock
    private LlmService llmService;
    
    @InjectMocks
    private PoemServiceImpl poemService;
    
    @Test
    void createPoem_shouldCreateSuccessfully() {
        // Arrange
        PoemEditDTO dto = new PoemEditDTO();
        dto.setTitleCn("静夜思");
        dto.setContentCn("床前明月光");
        dto.setAuthor("李白");
        dto.setDynasty("唐");
        
        when(poemMapper.countFreePoems()).thenReturn(0L);
        when(poemMapper.insert(any(Poem.class))).thenReturn(1);
        
        // Act
        Poem result = poemService.createPoem(dto);
        
        // Assert
        assertNotNull(result);
        assertEquals("静夜思", result.getTitleCn());
        assertEquals("李白", result.getAuthor());
        verify(poemMapper).insert(any(Poem.class));
    }
    
    @Test
    void createPoem_shouldThrowExceptionWhenFreePoemsExceedLimit() {
        // Arrange
        PoemEditDTO dto = new PoemEditDTO();
        dto.setTitleCn("静夜思");
        dto.setContentCn("床前明月光");
        dto.setIsFree(true);
        
        when(poemMapper.countFreePoems()).thenReturn(5L); // 已达上限
        
        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            poemService.createPoem(dto);
        });
    }
    
    @Test
    void getPoem_shouldReturnPoem() {
        // Arrange
        Poem mockPoem = new Poem();
        mockPoem.setId(1L);
        mockPoem.setTitleCn("静夜思");
        
        when(poemMapper.selectById(1L)).thenReturn(mockPoem);
        
        // Act
        Poem result = poemService.getPoemById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("静夜思", result.getTitleCn());
    }
    
    @Test
    void getPoem_shouldThrowExceptionWhenNotFound() {
        // Arrange
        when(poemMapper.selectById(999L)).thenReturn(null);
        
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            poemService.getPoemById(999L);
        });
    }
}
