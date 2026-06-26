package com.apitester.exception;

public class HttpRequestException extends RuntimeException {

    private final Integer statusCode;

    public HttpRequestException(String message) {
        super(message);
        this.statusCode = null;
    }

    public HttpRequestException(String message, Integer statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public HttpRequestException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
    }

    public Integer getStatusCode() {
        return statusCode;
    }
}
