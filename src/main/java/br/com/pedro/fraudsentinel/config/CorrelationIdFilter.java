package br.com.pedro.fraudsentinel.config;

import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

import org.jboss.logging.MDC;

import br.com.pedro.fraudsentinel.shared.ClockProvider;

@Provider
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    @Inject
    ClockProvider clockProvider;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String correlationId = requestContext.getHeaderString(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = clockProvider.generateCorrelationId();
        }
        MDC.put("correlationId", correlationId);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        String correlationId = MDC.get("correlationId") != null ? MDC.get("correlationId").toString() : null;
        if (correlationId != null) {
            MultivaluedMap<String, Object> headers = responseContext.getHeaders();
            headers.add(CORRELATION_ID_HEADER, correlationId);
        }
        MDC.clear();
    }
}
