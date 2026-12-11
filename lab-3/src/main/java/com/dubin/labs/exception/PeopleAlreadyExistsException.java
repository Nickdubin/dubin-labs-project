package com.dubin.labs.exception;

public class PeopleAlreadyExistsException extends BaseException {

    public PeopleAlreadyExistsException(String message) {
        super(409, "people.already.exists", message);
    }
}