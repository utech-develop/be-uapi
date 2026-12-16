package com.unou.presentation.validation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unou.presentation.rest.request.OrganizationRequests.DecisionRequest;
import com.unou.presentation.rest.request.OrganizationRequests.ProfileRequest;
import com.unou.presentation.rest.request.OrganizationRequests.PurchaseRequest;
import com.unou.presentation.rest.request.OrganizationRequests.SettlementRequest;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class OrganizationValidationTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @ValueSource(strings = {"1.9", "1.0", "1e1", "\"10\"", "false", "2147483648"})
    void rejectsInvalidSmsQuantity(String value) {
        String body = "{\"method\":\"CARD\",\"smsQty\":" + value + "}";
        assertThrows(JsonProcessingException.class, () -> mapper.readValue(body, PurchaseRequest.class));
    }

    @Test
    void acceptsInteger() throws JsonProcessingException {
        assertEquals(10, mapper.readValue("{\"method\":\"CARD\",\"smsQty\":10}", PurchaseRequest.class).smsQty());
    }

    @Test
    void rejectsFractionalAmountAndNumericDecision() {
        assertThrows(JsonProcessingException.class, () -> mapper.readValue("{\"amount\":550.9}", SettlementRequest.class));
        assertThrows(JsonProcessingException.class, () -> mapper.readValue("{\"approved\":1}", DecisionRequest.class));
        assertThrows(JsonProcessingException.class, () -> mapper.readValue("{\"actorUserId\":1.9}", ProfileRequest.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://.../", "https://example.org:65536", "http://example.org",
            "https://user@example.org", "https://a b", "https://example.org:0", "https://example.org/%ZZ"})
    void rejectsMalformedUrls(String input) {
        assertFalse(new HttpsUrl.Validator().isValid(input, null));
    }

    @Test
    void validatesTaxCodeAndOptionalLogo() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validateValue(ProfileRequest.class, "taxCode", "----------").isEmpty());
            assertTrue(validator.validateValue(ProfileRequest.class, "taxCode", "1234567890-123").isEmpty());
            assertTrue(validator.validateValue(ProfileRequest.class, "logoUrl", null).isEmpty());
            assertTrue(validator.validateValue(ProfileRequest.class, "logoUrl", "https://example.org/a?b=1").isEmpty());
        }
    }
}
