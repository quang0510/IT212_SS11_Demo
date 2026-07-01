package com.example.restapi.exception;

/**
 * Exception được ném ra khi dữ liệu đã tồn tại (409 CONFLICT)
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s đã tồn tại với %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
