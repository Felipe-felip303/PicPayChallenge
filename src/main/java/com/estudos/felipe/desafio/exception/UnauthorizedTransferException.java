package com.estudos.felipe.desafio.exception;

public class UnauthorizedTransferException extends RuntimeException {

    public UnauthorizedTransferException() {
    }

    public UnauthorizedTransferException(String message) {
        super(message);
    }
}
