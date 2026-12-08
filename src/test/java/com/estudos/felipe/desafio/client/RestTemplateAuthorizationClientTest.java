package com.estudos.felipe.desafio.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class RestTemplateAuthorizationClientTest {

    private static final String AUTHORIZATION_URL = "https://util.devi.tools/api/v2/authorize";

    @Mock
    private RestTemplate restTemplate;

    private RestTemplateAuthorizationClient authorizationClient;

    @BeforeEach
    void setUp() {
        authorizationClient = new RestTemplateAuthorizationClient(restTemplate, new ObjectMapper());
    }

    @Test
    void returnsTrueWhenServiceApprovesAuthorization() {
        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willReturn(ResponseEntity.ok("{\"status\":\"success\",\"data\":{\"authorization\":true}}"));

        assertThat(authorizationClient.authorize()).isTrue();
    }

    @Test
    void returnsFalseWhenServiceDeniesAuthorization() {
        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willReturn(ResponseEntity.ok("{\"data\":{\"authorization\":false}}"));

        assertThat(authorizationClient.authorize()).isFalse();
    }

    @Test
    void returnsFalseForMalformedOrEmptyResponse() {
        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willReturn(ResponseEntity.ok("not-json"));
        assertThat(authorizationClient.authorize()).isFalse();

        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willReturn(new ResponseEntity<>("", HttpStatus.OK));
        assertThat(authorizationClient.authorize()).isFalse();
    }

    @Test
    void returnsFalseWhenAuthorizationServiceFails() {
        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willThrow(new ResourceAccessException("timeout"));

        assertThat(authorizationClient.authorize()).isFalse();
    }

    @Test
    void returnsFalseForSuccessfulResponseWithoutApprovalDecision() {
        given(restTemplate.getForEntity(AUTHORIZATION_URL, String.class))
                .willReturn(ResponseEntity.ok("{\"status\":\"success\"}"));

        assertThat(authorizationClient.authorize()).isFalse();
    }
}
