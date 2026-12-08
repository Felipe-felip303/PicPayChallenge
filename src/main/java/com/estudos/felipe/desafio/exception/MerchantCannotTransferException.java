package com.estudos.felipe.desafio.exception;

public class MerchantCannotTransferException extends RuntimeException {

    public MerchantCannotTransferException() {
    }

    public MerchantCannotTransferException(String message) {
        super(message);
    }

    public MerchantCannotTransferException(Long userId) {
        super("Merchant user " + userId + " cannot send transfers");
    }
}
