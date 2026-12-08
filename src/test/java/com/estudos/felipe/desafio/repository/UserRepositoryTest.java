package com.estudos.felipe.desafio.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.estudos.felipe.desafio.domain.User;
import com.estudos.felipe.desafio.domain.UserType;
import com.estudos.felipe.desafio.domain.Wallet;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void persistsValidCommonUserAndFindsByEmail() {
        userRepository.saveAndFlush(validUser("user@email.com", "12345678901"));
        entityManager.clear();

        Optional<User> found = userRepository.findByEmail("user@email.com");
        assertThat(found).isPresent();
        User user = found.get();
        assertThat(user.getId()).isNotNull();
        assertThat(user.getCpfCnpj()).isEqualTo("12345678901");
        assertThat(user.getUserType()).isEqualTo(UserType.COMMON);

        Wallet wallet = walletRepository.findById(user.getWallet().getId()).orElseThrow();
        assertThat(wallet.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(wallet.getUser()).isNotNull();
        assertThat(wallet.getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    void rejectsDuplicateEmail() {
        userRepository.saveAndFlush(validUser("duplicate@email.com", "11111111111"));

        User duplicate = validUser("duplicate@email.com", "22222222222");

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(duplicate));
    }

    @Test
    void rejectsDuplicateCpfCnpj() {
        userRepository.saveAndFlush(validUser("first@email.com", "33333333333"));

        User duplicate = validUser("second@email.com", "33333333333");

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(duplicate));
    }

    private User validUser(String email, String cpfCnpj) {
        return User.builder()
                .fullName("Jane Doe")
                .cpfCnpj(cpfCnpj)
                .email(email)
                .password("secret")
                .userType(UserType.COMMON)
                .wallet(Wallet.builder().balance(new BigDecimal("1000.00")).build())
                .build();
    }
}