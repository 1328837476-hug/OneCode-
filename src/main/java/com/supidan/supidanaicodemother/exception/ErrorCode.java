package com.supidan.supidanaicodemother.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS(20000, "ok"),
    PARAMS_ERROR(40000, "请求参数错误"),
    NOT_LOGIN_ERROR(40100, "未登录"),
    NO_AUTH_ERROR(40101, "无访问权限"),
    NOT_FOUND_ERROR(40400, "请求数据不存在"),
    FORBIDDEN_ERROR(40300, "禁止访问"),
    SYSTEM_ERROR(50000, "系统内部异常"),
    OPERATION_ERROR(50001, "操作失败"),
    TOO_MANY_REQUEST(50002, "请求过于频繁");

    /**
     * 操作返回消息
     */
    private final String message;
    /**
     * 状态码
     */
    private final int code;

    ErrorCode(int code, String message) {
        this.message = message;
        this.code = code;
    }
}
