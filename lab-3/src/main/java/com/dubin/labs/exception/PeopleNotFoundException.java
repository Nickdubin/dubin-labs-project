package com.dubin.labs.exception;

public class PeopleNotFoundException extends BaseException {

    public PeopleNotFoundException(String message) {
        super(404, "people.not.found", message);
    }
}