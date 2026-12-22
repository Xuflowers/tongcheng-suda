package com.tongcheng.suda.common;

/**
 * 业务异常，Service 层校验失败时抛出，由全局异常处理器转为统一响应。
 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
