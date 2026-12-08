package com.estudos.felipe.desafio.client;

import java.math.BigDecimal;

public interface NotificationClient {

    void notify(Long payerId, Long payeeId, BigDecimal value);
}
