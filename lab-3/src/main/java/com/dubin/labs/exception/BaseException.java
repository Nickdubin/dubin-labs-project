package com.dubin.labs.exception;

public abstract class BaseException extends RuntimeException {

    private final int httpCode;

    private final String code;

    protected BaseException(int httpCode, String code, String message) {
        super(message);
        this.httpCode = httpCode;
        this.code = code;
    }

    protected BaseException(int httpCode, String code, String message, Throwable cause) {
        super(message, cause);
        this.httpCode = httpCode;
        this.code = code;
    }

    public int getHttpCode() {
        return httpCode;
    }

    public String getCode() {
        return code;
    }
}