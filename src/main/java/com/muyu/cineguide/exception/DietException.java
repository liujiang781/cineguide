package com.muyu.cineguide.exception;

import lombok.Getter;

@Getter
public class DietException extends RuntimeException {

    private final int status;

    // 原有调用默认视为服务端错误
    public DietException(String message) {
        this(500, message);
    }

    public DietException(String message, Throwable cause) {
        super(message, cause);
        this.status = 500;
    }

    public DietException(int status, String message) {
        super(message);
        this.status = status;
    }

}