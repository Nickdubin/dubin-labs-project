package com.dubin.labs.exception;

public class RepositoryException extends BaseException {

    public RepositoryException(String message, Throwable cause) {
        super(500, "database.error", message, cause);
    }
}