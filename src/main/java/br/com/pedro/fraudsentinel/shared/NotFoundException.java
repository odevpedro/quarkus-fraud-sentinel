package br.com.pedro.fraudsentinel.shared;

import jakarta.ws.rs.core.Response.Status;

public class NotFoundException extends BusinessException {
    public NotFoundException(String message) {
        super(message, Status.NOT_FOUND);
    }
}
