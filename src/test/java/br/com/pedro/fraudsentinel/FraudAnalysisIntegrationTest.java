package br.com.pedro.fraudsentinel;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;

@QuarkusTest
class FraudAnalysisIntegrationTest {

    @BeforeAll
    static void setup() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @DisplayName("Should APPROVE low risk transaction")
    void shouldApproveLowRiskTransaction() {
        var request = createRequest("CUS-LOW-001", new BigDecimal("100.00"),
                "Regular Store", "BR", "DEVICE-LOW-001");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/transactions/analyze")
                .then()
                .statusCode(200)
                .body("decision", equalTo("APPROVED"))
                .body("riskScore", lessThan(40))
                .body("transactionId", not(emptyString()));
    }

    @Test
    @DisplayName("Should send to MANUAL_REVIEW for high amount and unknown device")
    void shouldSendToManualReviewForHighAmountAndUnknownDevice() {
        var request = createRequest("CUS-MED-001", new BigDecimal("3000.00"),
                "Regular Store", "BR", "UNKNOWN-DEVICE-001");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/transactions/analyze")
                .then()
                .statusCode(200)
                .body("decision", equalTo("MANUAL_REVIEW"))
                .body("riskScore", greaterThanOrEqualTo(40));
    }

    @Test
    @DisplayName("Should BLOCK transaction with suspicious merchant and foreign country")
    void shouldBlockTransactionWithSuspiciousMerchantAndForeignCountry() {
        var request = createRequest("CUS-HIGH-001", new BigDecimal("5000.00"),
                "Suspicious Store", "US", "UNKNOWN-DEVICE-002");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/transactions/analyze")
                .then()
                .statusCode(200)
                .body("decision", equalTo("BLOCKED"))
                .body("riskScore", greaterThanOrEqualTo(80));
    }

    @Test
    @DisplayName("Should return 400 for invalid payload")
    void shouldReturn400ForInvalidPayload() {
        var invalidRequest = """
                {
                    "customerId": "",
                    "amount": -100,
                    "country": "BRA"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidRequest)
                .when()
                .post("/transactions/analyze")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Should register audit events for analyzed transaction")
    void shouldRegisterAuditEvents() {
        var request = createRequest("CUS-LOW-001", new BigDecimal("100.00"),
                "Regular Store", "BR", "DEVICE-LOW-001");

        String transactionId = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/transactions/analyze")
                .then()
                .extract()
                .path("transactionId");

        given()
                .when()
                .get("/transactions/{transactionId}/audit", transactionId)
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(6));
    }

    @Test
    @DisplayName("Should return 404 for non-existent transaction")
    void shouldReturn404ForNonExistentTransaction() {
        given()
                .when()
                .get("/transactions/NONEXISTENT-001")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("Should list fraud rules")
    void shouldListFraudRules() {
        given()
                .when()
                .get("/fraud/rules")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(7));
    }

    @Test
    @DisplayName("Should get customer risk profile")
    void shouldGetCustomerRiskProfile() {
        given()
                .when()
                .get("/customers/CUS-LOW-001/risk-profile")
                .then()
                .statusCode(200)
                .body("customerId", equalTo("CUS-LOW-001"))
                .body("riskLevel", equalTo("LOW"));
    }

    @Test
    @DisplayName("Should return 404 for non-existent customer risk profile")
    void shouldReturn404ForNonExistentCustomer() {
        given()
                .when()
                .get("/customers/NONEXISTENT/risk-profile")
                .then()
                .statusCode(404);
    }

    private String createRequest(String customerId, BigDecimal amount, String merchant,
                                  String country, String deviceId) {
        return String.format("""
                {
                    "accountId": "ACC-001",
                    "customerId": "%s",
                    "amount": %s,
                    "merchant": "%s",
                    "country": "%s",
                    "channel": "MOBILE",
                    "transactionType": "PIX",
                    "deviceId": "%s",
                    "occurredAt": "%s"
                }
                """, customerId, amount, merchant, country, deviceId, LocalDateTime.now().toString());
    }
}
