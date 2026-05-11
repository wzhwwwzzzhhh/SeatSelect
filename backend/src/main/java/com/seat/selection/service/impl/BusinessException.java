package com.seat.selection.service.impl;

import com.seat.selection.common.StatusCode;

public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(StatusCode statusCode, String message) {
        super(message);
        this.code = statusCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
