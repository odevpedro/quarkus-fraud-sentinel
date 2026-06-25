package br.com.pedro.fraudsentinel.customer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import br.com.pedro.fraudsentinel.device.DeviceService;
import br.com.pedro.fraudsentinel.device.KnownDevice;

@Path("/customers")
@Tag(name = "Customers", description = "Customer risk profile endpoints")
@Produces(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @Inject
    CustomerProfileService customerProfileService;

    @Inject
    DeviceService deviceService;

    @GET
    @Path("/{customerId}/risk-profile")
    @Operation(summary = "Get customer risk profile", description = "Returns the customer profile, average transaction amount, usual country, risk level and known devices")
    public Response getRiskProfile(@PathParam("customerId") String customerId) {
        CustomerProfile profile = customerProfileService.getByCustomerId(customerId);
        List<KnownDevice> devices = deviceService.findByCustomerId(customerId);

        Map<String, Object> response = new HashMap<>();
        response.put("customerId", profile.getCustomerId());
        response.put("name", profile.getName());
        response.put("document", profile.getDocument());
        response.put("segment", profile.getSegment());
        response.put("usualCountry", profile.getUsualCountry());
        response.put("averageTransactionAmount", profile.getAverageTransactionAmount());
        response.put("riskLevel", profile.getRiskLevel());
        response.put("knownDevices", devices);

        return Response.ok(response).build();
    }
}
