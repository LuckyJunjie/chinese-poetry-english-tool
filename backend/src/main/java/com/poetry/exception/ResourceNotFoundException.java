package com.poetry.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * 资源不存在异常
 */
@Getter
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    
    private final String resource;
    private final Long id;
    
    public ResourceNotFoundException(String resource, Long id) {
        super(String.format("%s with id %d not found", resource, id));
        this.resource = resource;
        this.id = id;
    }
    
    public ResourceNotFoundException(String message) {
        super(message);
        this.resource = null;
        this.id = null;
    }
}
