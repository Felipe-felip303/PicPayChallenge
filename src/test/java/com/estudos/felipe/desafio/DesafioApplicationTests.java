package com.estudos.felipe.desafio;

import static org.assertj.core.api.Assertions.assertThat;

import com.estudos.felipe.desafio.config.SeedDataInitializer;
import com.estudos.felipe.desafio.domain.User;
import com.estudos.felipe.desafio.domain.UserType;
import com.estudos.felipe.desafio.repository.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DesafioApplicationTests {

    private static final String PAYER_EMAIL = "common.payer@example.com";
    private static final String MERCHANT_EMAIL = "merchant.payee@example.com";

    @Autowired
    private SeedDataInitializer seedDataInitializer;

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void seedsPayerAndMerchantWithWalletsOnlyOnce() {
        User payer = userRepository.findByEmail(PAYER_EMAIL).orElseThrow();
        payer.getWallet().setBalance(new BigDecimal("250.00"));
        userRepository.save(payer);

        seedDataInitializer.run();
        seedDataInitializer.run();

        assertThat(userRepository.findAll()).hasSize(2);
        assertThat(userRepository.findByEmail(PAYER_EMAIL)).get()
                .satisfies(savedPayer -> {
                    assertThat(savedPayer.getUserType()).isEqualTo(UserType.COMMON);
                    assertThat(savedPayer.getWallet()).isNotNull();
                    assertThat(savedPayer.getWallet().getBalance()).isEqualByComparingTo("250.00");
                });
        assertThat(userRepository.findByEmail(MERCHANT_EMAIL)).get()
                .satisfies(savedMerchant -> {
                    assertThat(savedMerchant.getUserType()).isEqualTo(UserType.MERCHANT);
                    assertThat(savedMerchant.getWallet()).isNotNull();
                    assertThat(savedMerchant.getWallet().getBalance()).isEqualByComparingTo("0.00");
                });
    }
}



