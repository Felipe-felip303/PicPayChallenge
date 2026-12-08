package com.estudos.felipe.desafio.config;

import com.estudos.felipe.desafio.domain.User;
import com.estudos.felipe.desafio.domain.UserType;
import com.estudos.felipe.desafio.domain.Wallet;
import com.estudos.felipe.desafio.repository.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SeedDataInitializer implements CommandLineRunner {

    private static final String PAYER_EMAIL = "common.payer@example.com";
    private static final String MERCHANT_EMAIL = "merchant.payee@example.com";

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        ensureUser("Common Payer", "11111111111", PAYER_EMAIL,
                UserType.COMMON, new BigDecimal("1000.00"));
        ensureUser("Merchant Payee", "22222222222222", MERCHANT_EMAIL,
                UserType.MERCHANT, BigDecimal.ZERO);
    }

    private void ensureUser(String fullName, String cpfCnpj, String email,
                            UserType userType, BigDecimal initialBalance) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            user = User.builder()
                    .fullName(fullName)
                    .cpfCnpj(cpfCnpj)
                    .email(email)
                    .password("development-seed-password")
                    .userType(userType)
                    .wallet(Wallet.builder().balance(initialBalance).build())
                    .build();
        } else if (user.getWallet() == null) {
            user.setWallet(Wallet.builder().balance(initialBalance).build());
        } else {
            return;
        }

        userRepository.save(user);
        log.info("Created development seed user: {}", email);
    }
}

