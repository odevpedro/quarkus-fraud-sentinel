package br.com.pedro.fraudsentinel.transaction;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.com.pedro.fraudsentinel.audit.FraudAuditEvent;
import br.com.pedro.fraudsentinel.transaction.dto.AnalyzeTransactionRequest;
import br.com.pedro.fraudsentinel.transaction.dto.AnalyzeTransactionResponse;
import br.com.pedro.fraudsentinel.transaction.dto.FraudReasonResponse;

@Path("/transactions")
@Tag(name = "Transactions", description = "Transaction fraud analysis endpoints")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TransactionResource {

    @Inject
    TransactionService transactionService;

    @POST
    @Path("/analyze")
    @Operation(summary = "Analyze a transaction for fraud", description = "Receives a transaction, executes fraud rules, calculates risk score, and returns a decision")
    public Response analyze(@Valid AnalyzeTransactionRequest request) {
        AnalyzeTransactionResponse response = transactionService.analyze(request);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{transactionId}")
    @Operation(summary = "Get transaction by ID", description = "Returns the full transaction details")
    public Response getTransaction(@PathParam("transactionId") String transactionId) {
        TransactionEntity entity = transactionService.findByTransactionId(transactionId);
        return Response.ok(entity).build();
    }

    @GET
    @Path("/{transactionId}/decision")
    @Operation(summary = "Get transaction decision", description = "Returns the decision, risk score and reasons for a transaction")
    public Response getDecision(@PathParam("transactionId") String transactionId) {
        var response = transactionService.findDecisionByTransactionId(transactionId);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{transactionId}/audit")
    @Operation(summary = "Get transaction audit trail", description = "Returns the full audit timeline of the fraud analysis")
    public Response getAudit(@PathParam("transactionId") String transactionId) {
        List<FraudAuditEvent> auditEvents = transactionService.findAuditByTransactionId(transactionId);
        return Response.ok(auditEvents).build();
    }
}
