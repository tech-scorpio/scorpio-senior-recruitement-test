package com.scorpio.exception;

public class PlcException extends RuntimeException {

    public PlcException(String message) {
        super(message);
    }

    public PlcException(String message, Throwable cause) {
        super(message, cause);
    }
}
