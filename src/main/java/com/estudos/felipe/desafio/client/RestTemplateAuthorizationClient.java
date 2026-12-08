package com.estudos.felipe.desafio.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class RestTemplateAuthorizationClient implements AuthorizationClient {

    private static final String AUTHORIZATION_URL = "https://util.devi.tools/api/v2/authorize";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public RestTemplateAuthorizationClient(RestTemplate restTemplate) {
        this(restTemplate, new ObjectMapper());
    }

    @Autowired
    public RestTemplateAuthorizationClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean authorize() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(AUTHORIZATION_URL, String.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null
                    || response.getBody().isBlank()) {
                return false;
            }

            JsonNode body = objectMapper.readTree(response.getBody());
            return isApproved(body);
        } catch (Exception exception) {
            log.warn("Authorization service failed; transfer will be denied", exception);
            return false;
        }
    }

    private boolean isApproved(JsonNode body) {
        if (body == null || !body.isObject()) {
            return false;
        }

        JsonNode data = body.get("data");
        if (data != null && data.isObject()) {
            JsonNode authorization = data.get("authorization");
            if (authorization != null && authorization.isBoolean()) {
                return authorization.booleanValue();
            }
        }

        JsonNode authorization = body.get("authorization");
        return authorization != null && authorization.isBoolean() && authorization.booleanValue();
    }
}
