package com.example.session2_ex5.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GenieException.class)
    public ResponseEntity<Map<String, String>> handleGenieException(GenieException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("error", "Lời cảnh báo từ Thần Đèn");
        errors.put("message", ex.getMessage());
        return new ResponseEntity<>(errors, ex.getStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("error", "Yêu cầu không hợp lệ");
        errors.put("message", "Cú pháp điều ước sai hoặc thiếu thông tin dữ liệu truyền vào!");
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}