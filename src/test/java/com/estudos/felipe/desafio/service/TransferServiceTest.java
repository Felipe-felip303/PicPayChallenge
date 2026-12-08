package com.estudos.felipe.desafio.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private AuthorizationClient authorizationClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        given(authorizationClient.authorize()).willReturn(true);
    }

    @Test
    void transferSuccessfullyDebitsPayerAndCreditsPayee() {
        User payer = buildCommonUser(1L, "100.00");
        User payee = buildCommonUser(2L, "50.00");

        given(userRepository.findById(1L)).willReturn(Optional.of(payer));
        given(userRepository.findById(2L)).willReturn(Optional.of(payee));

        transferService.transfer(1L, 2L, new BigDecimal("25.00"));

        ArgumentCaptor<Wallet> captor = ArgumentCaptor.forClass(Wallet.class);
        verify(walletRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        verify(notificationClient).notify(1L, 2L, new BigDecimal("25.00"));

        Wallet savedPayerWallet = captor.getAllValues().get(0);
        Wallet savedPayeeWallet = captor.getAllValues().get(1);
        assertThat(savedPayerWallet.getBalance()).isEqualByComparingTo("75.00");
        assertThat(savedPayeeWallet.getBalance()).isEqualByComparingTo("75.00");
    }

    @Test
    void throwsUserNotFoundExceptionWhenPayerNotFound() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("10.00")))
                .isInstanceOf(UserNotFoundException.class);

        verify(walletRepository, never()).save(any());
        verify(notificationClient, never()).notify(any(), any(), any());
    }

    @Test
    void throwsUserNotFoundExceptionWhenPayeeNotFound() {
        User payer = buildCommonUser(1L, "100.00");
        given(userRepository.findById(1L)).willReturn(Optional.of(payer));
        given(userRepository.findById(2L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("10.00")))
                .isInstanceOf(UserNotFoundException.class);

        verify(walletRepository, never()).save(any());
        verify(notificationClient, never()).notify(any(), any(), any());
    }

    @Test
    void throwsMerchantCannotTransferExceptionWhenPayerIsMerchant() {
        User merchantPayer = User.builder()
                .id(1L)
                .fullName("Merchant")
                .cpfCnpj("12345678901234")
                .email("merchant@email.com")
                .password("secret")
                .userType(UserType.MERCHANT)
                .wallet(Wallet.builder().id(1L).balance(new BigDecimal("500.00")).build())
                .build();
        User payee = buildCommonUser(2L, "100.00");

        given(userRepository.findById(1L)).willReturn(Optional.of(merchantPayer));
        given(userRepository.findById(2L)).willReturn(Optional.of(payee));

        assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("10.00")))
                .isInstanceOf(MerchantCannotTransferException.class);

        verify(walletRepository, never()).save(any());
        verify(notificationClient, never()).notify(any(), any(), any());
    }

    @Test
    void throwsInsufficientBalanceExceptionWhenBalanceTooLow() {
        User payer = buildCommonUser(1L, "10.00");
        User payee = buildCommonUser(2L, "0.00");

        given(userRepository.findById(1L)).willReturn(Optional.of(payer));
        given(userRepository.findById(2L)).willReturn(Optional.of(payee));

        assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("50.00")))
                .isInstanceOf(InsufficientBalanceException.class);

        verify(walletRepository, never()).save(any());
        verify(authorizationClient, never()).authorize();
        verify(notificationClient, never()).notify(any(), any(), any());
    }

    @Test
    void throwsUnauthorizedTransferExceptionWhenAuthorizationIsDenied() {
        User payer = buildCommonUser(1L, "100.00");
        User payee = buildCommonUser(2L, "0.00");

        given(userRepository.findById(1L)).willReturn(Optional.of(payer));
        given(userRepository.findById(2L)).willReturn(Optional.of(payee));
        given(authorizationClient.authorize()).willReturn(false);

        assertThatThrownBy(() -> transferService.transfer(1L, 2L, new BigDecimal("25.00")))
                .isInstanceOf(UnauthorizedTransferException.class);

        verify(walletRepository, never()).save(any());
        verify(notificationClient, never()).notify(any(), any(), any());
    }

    @Test
    void succeedsWhenBalanceExactlyEqualsValue() {
        User payer = buildCommonUser(1L, "25.00");
        User payee = buildCommonUser(2L, "0.00");

        given(userRepository.findById(1L)).willReturn(Optional.of(payer));
        given(userRepository.findById(2L)).willReturn(Optional.of(payee));

        transferService.transfer(1L, 2L, new BigDecimal("25.00"));

        ArgumentCaptor<Wallet> captor = ArgumentCaptor.forClass(Wallet.class);
        verify(walletRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        verify(notificationClient).notify(1L, 2L, new BigDecimal("25.00"));

        Wallet savedPayerWallet = captor.getAllValues().get(0);
        Wallet savedPayeeWallet = captor.getAllValues().get(1);
        assertThat(savedPayerWallet.getBalance()).isEqualByComparingTo("0.00");
        assertThat(savedPayeeWallet.getBalance()).isEqualByComparingTo("25.00");
    }

    private User buildCommonUser(Long id, String balance) {
        return User.builder()
                .id(id)
                .fullName("User " + id)
                .cpfCnpj("cpf" + id)
                .email("user" + id + "@email.com")
                .password("secret")
                .userType(UserType.COMMON)
                .wallet(Wallet.builder().id(id).balance(new BigDecimal(balance)).build())
                .build();
    }
}
