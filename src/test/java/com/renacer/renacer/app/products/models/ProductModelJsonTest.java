package com.renacer.renacer.app.products.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

class ProductModelJsonTest {

    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void exponeEstadoCalculadoConNombresEstables() throws Exception {
        ProductModel product = new ProductModel();
        product.setPrice(100.0);
        product.setSalePrice(80.0);
        product.setSaleEndsAt(Instant.parse("2999-01-01T00:00:00Z"));
        product.setCreated_at(new Date());

        JsonNode json = mapper.readTree(mapper.writeValueAsString(product));

        assertTrue(json.get("isNew").asBoolean());
        assertTrue(json.get("onSale").asBoolean());
        assertEquals(80.0, json.get("finalPrice").asDouble());
        assertEquals("ACTIVE", json.get("saleStatus").asText());
        assertEquals("2999-01-01T00:00:00Z", json.get("saleEndsAt").asText());
        assertFalse(json.has("new"));
        assertFalse(json.has("badge"));
    }
}
