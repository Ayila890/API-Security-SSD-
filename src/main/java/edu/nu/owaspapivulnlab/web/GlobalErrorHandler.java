package edu.nu.owaspapivulnlab.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// FIX API9-Improper Assets Management: Secure error handling with minimal information disclosure
@ControllerAdvice
public class GlobalErrorHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception e) {
        // FIX API9: Generate error ID for tracking and log full details server-side
        String errorId = UUID.randomUUID().toString();
        logger.error("Error ID: {} - Exception occurred: {}", errorId, e.getMessage(), e);
        
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("error", "Internal server error");
        errorMap.put("errorId", errorId);
        errorMap.put("timestamp", LocalDateTime.now());
        
        // FIX API9: Don't expose internal error details to client
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMap);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<?> handleDataAccessException(DataAccessException e) {
        // FIX API9: Log full error details but return generic message
        String errorId = UUID.randomUUID().toString();
        logger.error("Error ID: {} - Database error occurred: {}", errorId, e.getMessage(), e);
        
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("error", "Database operation failed");
        errorMap.put("errorId", errorId);
        errorMap.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMap);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException e) {
        // FIX API9: These are usually validation errors, safe to show message
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("error", e.getMessage());
        errorMap.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationException(MethodArgumentNotValidException e) {
        // FIX API9: Handle validation errors appropriately
        Map<String, Object> errorMap = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();
        
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        
        errorMap.put("error", "Validation failed");
        errorMap.put("fieldErrors", fieldErrors);
        errorMap.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMap);
    }
}
