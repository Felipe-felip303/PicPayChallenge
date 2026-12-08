package com.estudos.felipe.desafio.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException() {
    }

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(Long userId, BigDecimal available, BigDecimal requested) {
        super("User " + userId + " has insufficient balance. Available: " + available + ", requested: " + requested);
    }
}
