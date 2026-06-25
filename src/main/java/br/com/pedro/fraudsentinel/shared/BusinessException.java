package br.com.pedro.fraudsentinel.shared;

import jakarta.ws.rs.core.Response.Status;

public class BusinessException extends RuntimeException {
    private final Status status;

    public BusinessException(String message, Status status) {
        super(message);
        this.status = status;
    }

    public BusinessException(String message) {
        super(message);
        this.status = Status.BAD_REQUEST;
    }

    public Status getStatus() {
        return status;
    }
}
