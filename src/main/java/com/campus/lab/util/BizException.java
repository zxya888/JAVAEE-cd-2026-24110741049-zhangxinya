package com.campus.lab.util;

/** 业务校验异常，由 Servlet 统一捕获并展示友好提示 */
public class BizException extends RuntimeException {
    public BizException(String message) {
        super(message);
    }

    public BizException(String message, Throwable cause) {
        super(message, cause);
    }
}
