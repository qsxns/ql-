package com.campuseats.common.exception;

import lombok.Getter;

/**
 * 业务异常——在 Service 层抛出, 由全局异常处理器捕获并转为统一响应
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }
}
