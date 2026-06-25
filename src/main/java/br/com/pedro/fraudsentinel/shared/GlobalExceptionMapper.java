package br.com.pedro.fraudsentinel.shared;

import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.stream.Collectors;

import org.jboss.logging.MDC;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Inject
    ClockProvider clockProvider;

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        String correlationId = MDC.get("correlationId") != null ? MDC.get("correlationId").toString() : "unknown";

        if (exception instanceof BusinessException be) {
            return buildResponse(be.getStatus().getStatusCode(), be.getStatus().getReasonPhrase(), be.getMessage(), correlationId);
        }

        if (exception instanceof ConstraintViolationException cve) {
            String message = cve.getConstraintViolations().stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            return buildResponse(400, "Bad Request", message, correlationId);
        }

        return buildResponse(500, "Internal Server Error", exception.getMessage() != null ? exception.getMessage() : "Unexpected error", correlationId);
    }

    private Response buildResponse(int status, String error, String message, String correlationId) {
        ErrorResponse errorResponse = new ErrorResponse(
                status,
                error,
                message,
                uriInfo != null ? uriInfo.getPath() : "/unknown",
                correlationId
        );
        return Response.status(status).entity(errorResponse).build();
    }
}
