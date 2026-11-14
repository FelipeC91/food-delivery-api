package com.mypersonalportifolio.food_delivery_api.infrastructure.rest.security.authorization_server;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthSecurityConfigTest {

    @Test
    void authorizationMapperReadsUuidClaimsFromExistingAuthorizations() throws Exception {
        UUID userId = UUID.randomUUID();
        var mapper = AuthSecurityConfig.authorizationJsonMapper();
        Map<String, Object> claimData = new LinkedHashMap<>();
        claimData.put("user_id", userId);
        Map<String, Object> attributes = new LinkedHashMap<>();
        attributes.put("metadata.token.claims", claimData);
        var storedAuthorization = new StoredAuthorization(attributes);
        String json = mapper.writeValueAsString(storedAuthorization);

        StoredAuthorization authorization = mapper.readValue(json, StoredAuthorization.class);
        Map<?, ?> claims = (Map<?, ?>) authorization.attributes().get("metadata.token.claims");

        assertEquals(userId, claims.get("user_id"));
    }

    record StoredAuthorization(Map<String, Object> attributes) {
    }
}
