package com.seat.selection.common;

public enum StatusCode {
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    USER_DISABLED(4001, "账号已被禁用"),
    USER_BANNED(4002, "账号已被封禁"),
    PASSWORD_ERROR(4003, "密码错误"),
    USER_EXIST(4004, "用户已存在"),
    SEAT_UNAVAILABLE(4101, "座位不可用"),
    TIME_CONFLICT(4102, "时间段冲突"),
    VIOLATION_LIMIT(4103, "违约次数已达上限"),
    RESERVATION_CLOSED(4104, "预约已结束");

    private final int code;
    private final String message;

    StatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
