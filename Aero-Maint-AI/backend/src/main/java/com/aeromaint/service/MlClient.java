package com.aeromaint.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Component
public class MlClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public MlClient(RestClient mlRestClient, ObjectMapper objectMapper) {
        this.restClient = mlRestClient;
        this.objectMapper = objectMapper;
    }

    public JsonNode train(Map<String, Object> payload) {
        return post("/train", payload);
    }

    public JsonNode predict(Map<String, Object> features) {
        return post("/predict", features);
    }

    public JsonNode health() {
        try {
            String body = restClient.get().uri("/health").retrieve().body(String.class);
            return objectMapper.readTree(body == null ? "{}" : body);
        } catch (RestClientException ex) {
            throw new IllegalStateException("ML service is unavailable at the configured URL", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to parse ML service response", ex);
        }
    }

    private JsonNode post(String uri, Map<String, Object> payload) {
        try {
            String body = restClient.post().uri(uri).body(payload).retrieve().body(String.class);
            return objectMapper.readTree(body == null ? "{}" : body);
        } catch (RestClientException ex) {
            throw new IllegalStateException("ML service is unavailable at the configured URL", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to parse ML service response", ex);
        }
    }
}
