package com.estudos.felipe.desafio.client;

import java.math.BigDecimal;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class RestTemplateNotificationClient implements NotificationClient {

    private static final String NOTIFICATION_URL = "https://util.devi.tools/api/v1/notify";

    private final RestTemplate restTemplate;

    public RestTemplateNotificationClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void notify(Long payerId, Long payeeId, BigDecimal value) {
        try {
            Map<String, Object> request = Map.of(
                    "payer", payerId,
                    "payee", payeeId,
                    "value", value
            );
            restTemplate.postForLocation(NOTIFICATION_URL, request);
        } catch (RuntimeException exception) {
            log.warn("Notification service unavailable for transfer from payer {} to payee {}",
                    payerId, payeeId, exception);
        }
    }
}
