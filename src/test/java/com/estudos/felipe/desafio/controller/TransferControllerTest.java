package com.estudos.felipe.desafio.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.estudos.felipe.desafio.dto.TransferRequest;
import com.estudos.felipe.desafio.exception.InsufficientBalanceException;
import com.estudos.felipe.desafio.exception.MerchantCannotTransferException;
import com.estudos.felipe.desafio.exception.UnauthorizedTransferException;
import com.estudos.felipe.desafio.exception.UserNotFoundException;
import com.estudos.felipe.desafio.service.TransferService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferService transferService;

    @Test
    void shouldReturnOkWhenTransferSucceeds() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":100.0,\"payer\":4,\"payee\":15}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer completed successfully"));
    }

    @Test
    void shouldReturnNotFoundWhenPayerDoesNotExist() throws Exception {
        doThrow(new UserNotFoundException(4L))
                .when(transferService)
                .transfer(4L, 15L, new BigDecimal("100.0"));

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":100.0,\"payer\":4,\"payee\":15}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnUnprocessableEntityWhenBusinessRuleIsViolated() throws Exception {
        doThrow(new MerchantCannotTransferException(4L))
                .when(transferService)
                .transfer(4L, 15L, new BigDecimal("100.0"));

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":100.0,\"payer\":4,\"payee\":15}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldReturnForbiddenWhenAuthorizationFails() throws Exception {
        doThrow(new UnauthorizedTransferException("Transfer not authorized by the external service"))
                .when(transferService)
                .transfer(4L, 15L, new BigDecimal("100.0"));

        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":100.0,\"payer\":4,\"payee\":15}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnBadRequestWhenPayloadIsInvalid() throws Exception {
        mockMvc.perform(post("/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"value\":0,\"payer\":0,\"payee\":0}"))
                .andExpect(status().isBadRequest());
    }
}
