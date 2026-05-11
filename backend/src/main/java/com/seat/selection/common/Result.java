package com.seat.selection.common;

public class Result<T> {
    private int code;
    private String message;
    private T data;

    private Result() {}

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(StatusCode.SUCCESS.getCode(), StatusCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> success() {
        return new Result<>(StatusCode.SUCCESS.getCode(), StatusCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> created(T data) {
        return new Result<>(StatusCode.CREATED.getCode(), StatusCode.CREATED.getMessage(), data);
    }

    public static <T> Result<T> error(StatusCode statusCode) {
        return new Result<>(statusCode.getCode(), statusCode.getMessage(), null);
    }

    public static <T> Result<T> error(StatusCode statusCode, String message) {
        return new Result<>(statusCode.getCode(), message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
