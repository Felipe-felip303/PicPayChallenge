package com.estudos.felipe.desafio.client;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class RestTemplateNotificationClientTest {

    private static final String NOTIFICATION_URL = "https://util.devi.tools/api/v1/notify";

    @Mock
    private RestTemplate restTemplate;

    @Test
    void postsTransferNotificationToNotifier() {
        RestTemplateNotificationClient client = new RestTemplateNotificationClient(restTemplate);

        client.notify(1L, 2L, new BigDecimal("25.00"));

        ArgumentCaptor<Map<String, Object>> requestCaptor = ArgumentCaptor.forClass(Map.class);
        verify(restTemplate).postForLocation(eq(NOTIFICATION_URL), requestCaptor.capture());
        org.assertj.core.api.Assertions.assertThat(requestCaptor.getValue())
                .containsEntry("payer", 1L)
                .containsEntry("payee", 2L)
                .containsEntry("value", new BigDecimal("25.00"));
    }

    @Test
    void toleratesNotifierFailureWithoutThrowing() {
        doThrow(new RestClientException("service unavailable"))
                .when(restTemplate)
                .postForLocation(eq(NOTIFICATION_URL), anyMap());

        RestTemplateNotificationClient client = new RestTemplateNotificationClient(restTemplate);

        assertThatCode(() -> client.notify(1L, 2L, new BigDecimal("25.00")))
                .doesNotThrowAnyException();
    }
}
