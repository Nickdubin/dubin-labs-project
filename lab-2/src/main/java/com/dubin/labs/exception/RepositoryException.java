package com.dubin.labs.exception;

public class RepositoryException extends RuntimeException {

    public static final int HTTP_CODE = 500;

    public static final String CODE = "database.error";

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public int getHttpCode() {
        return HTTP_CODE;
    }

    public String getCode() {
        return CODE;
    }
}
