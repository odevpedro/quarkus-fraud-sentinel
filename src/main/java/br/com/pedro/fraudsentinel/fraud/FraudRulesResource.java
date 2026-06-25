package br.com.pedro.fraudsentinel.fraud;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.com.pedro.fraudsentinel.fraud.rules.FraudRule;

@Path("/fraud/rules")
@Tag(name = "Fraud Rules", description = "Fraud rule information endpoints")
@Produces(MediaType.APPLICATION_JSON)
public class FraudRulesResource {

    @Any
    @Inject
    Instance<FraudRule> fraudRules;

    @GET
    @Operation(summary = "List fraud rules", description = "Returns all implemented fraud rules with descriptions and active status")
    public Response listRules() {
        List<FraudRuleResponse> rules = new ArrayList<>();
        for (FraudRule rule : fraudRules) {
            rules.add(new FraudRuleResponse(rule.getName(), rule.getDescription(), rule.isEnabled()));
        }
        return Response.ok(rules).build();
    }

    public static class FraudRuleResponse {
        private String name;
        private String description;
        private boolean active;

        public FraudRuleResponse() {
        }

        public FraudRuleResponse(String name, String description, boolean active) {
            this.name = name;
            this.description = description;
            this.active = active;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }
}
