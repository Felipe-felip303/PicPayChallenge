package com.estudos.felipe.desafio.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @NotNull(message = "Value is required")
    @DecimalMin(value = "0.01", message = "Value must be greater than zero")
    private BigDecimal value;

    @NotNull(message = "Payer is required")
    @Positive(message = "Payer must be a positive id")
    private Long payer;

    @NotNull(message = "Payee is required")
    @Positive(message = "Payee must be a positive id")
    private Long payee;
}
