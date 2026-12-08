package com.estudos.felipe.desafio.service;

import com.estudos.felipe.desafio.client.AuthorizationClient;
import com.estudos.felipe.desafio.client.NotificationClient;
import com.estudos.felipe.desafio.domain.User;
import com.estudos.felipe.desafio.domain.UserType;
import com.estudos.felipe.desafio.domain.Wallet;
import com.estudos.felipe.desafio.exception.InsufficientBalanceException;
import com.estudos.felipe.desafio.exception.MerchantCannotTransferException;
import com.estudos.felipe.desafio.exception.UnauthorizedTransferException;
import com.estudos.felipe.desafio.exception.UserNotFoundException;
import com.estudos.felipe.desafio.repository.UserRepository;
import com.estudos.felipe.desafio.repository.WalletRepository;
import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
public class TransferService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final AuthorizationClient authorizationClient;
    private final NotificationClient notificationClient;

    public TransferService(UserRepository userRepository,
                          WalletRepository walletRepository,
                          AuthorizationClient authorizationClient,
                          NotificationClient notificationClient) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.authorizationClient = authorizationClient;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public void transfer(Long payerId, Long payeeId, BigDecimal value) {
        log.info("Starting transfer of {} from payer {} to payee {}", value, payerId, payeeId);

        User payer = userRepository.findById(payerId)
                .orElseThrow(() -> new UserNotFoundException(payerId));

        User payee = userRepository.findById(payeeId)
                .orElseThrow(() -> new UserNotFoundException(payeeId));

        if (payer.getUserType() == UserType.MERCHANT) {
            throw new MerchantCannotTransferException(payerId);
        }

        Wallet payerWallet = payer.getWallet();
        if (payerWallet.getBalance().compareTo(value) < 0) {
            throw new InsufficientBalanceException(payerId, payerWallet.getBalance(), value);
        }

        if (!authorizationClient.authorize()) {
            throw new UnauthorizedTransferException("Transfer not authorized by the external service");
        }

        Wallet payeeWallet = payee.getWallet();

        payerWallet.setBalance(payerWallet.getBalance().subtract(value));
        payeeWallet.setBalance(payeeWallet.getBalance().add(value));

        walletRepository.save(payerWallet);
        walletRepository.save(payeeWallet);

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    notifyTransfer(payerId, payeeId, value);
                }
            });
        } else {
            notifyTransfer(payerId, payeeId, value);
        }

        log.info("Transfer of {} from payer {} to payee {} completed successfully", value, payerId, payeeId);
    }

    private void notifyTransfer(Long payerId, Long payeeId, BigDecimal value) {
        try {
            notificationClient.notify(payerId, payeeId, value);
        } catch (RuntimeException exception) {
            log.warn("Notification for transfer from payer {} to payee {} failed on the post-commit step",
                    payerId, payeeId, exception);
        }
    }
}
