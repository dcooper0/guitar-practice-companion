package com.guitarpractice.practice_companion.exception;

public class UnauthorisedActionException extends RuntimeException {
    public UnauthorisedActionException(String message) {
        super(message);
    }
}
