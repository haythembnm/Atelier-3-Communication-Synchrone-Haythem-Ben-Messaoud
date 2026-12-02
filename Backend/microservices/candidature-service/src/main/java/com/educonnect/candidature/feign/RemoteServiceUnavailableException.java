package com.educonnect.candidature.feign;

public class RemoteServiceUnavailableException extends RuntimeException {

    public RemoteServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
