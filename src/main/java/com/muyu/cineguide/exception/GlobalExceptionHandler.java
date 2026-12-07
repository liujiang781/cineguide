package com.muyu.cineguide.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DietException.class)
    public ResponseEntity<Map<String,String>> handleUnreadable(DietException e){
        String message = e.getStatus() >= 500
                ? "服务暂时不可用，请稍后重试"
                : e.getMessage();

        return ResponseEntity.status(e.getStatus()).body(Map.of(
                "code", "DIET_ERROR",
                "message", message
        ));
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(
            HttpMessageNotReadableException e) {

        return ResponseEntity.badRequest().body(Map.of(
                "code", "INVALID_REQUEST",
                "message", "请求格式错误，请检查 JSON 格式、字段类型和 sourceMode"
        ));
    }

}
