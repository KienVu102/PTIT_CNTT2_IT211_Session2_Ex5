package com.example.session2_ex5.exception;

import org.springframework.http.HttpStatus;

public class GenieException extends RuntimeException {
    private final HttpStatus status;

    public GenieException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}