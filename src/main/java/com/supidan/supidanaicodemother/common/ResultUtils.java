package com.supidan.supidanaicodemother.common;

import com.supidan.supidanaicodemother.exception.ErrorCode;

public class ResultUtils {


    /**
     * 成功
     * @param data
     * @param <T>
     * @return
     */
    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>(0, data, "ok");
    }
    /**
     * 失败
     * @param errorCode
     * @return
     */
    public static <T> BaseResponse<?> error(ErrorCode errorCode) {
        return new BaseResponse<>(errorCode);
    }
    /**
     * 失败
     * @param code
     * @param message
     * @return
     */
    public static <T> BaseResponse<?> error(int code, String message) {
        return new BaseResponse<>(code, null, message);
    }
    /**
     * 错误
     * @param errorCode
     * @param message
     * @return
     */
    public static <T> BaseResponse<?> error(ErrorCode errorCode, String message) {
        return new BaseResponse<>(errorCode.getCode(), null, message);
    }
}
