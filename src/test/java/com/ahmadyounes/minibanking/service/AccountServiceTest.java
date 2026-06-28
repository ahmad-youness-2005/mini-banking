package com.ahmadyounes.minibanking.service;

import com.ahmadyounes.minibanking.dto.AccountResponse;
import com.ahmadyounes.minibanking.entity.Account;
import com.ahmadyounes.minibanking.entity.User;
import com.ahmadyounes.minibanking.exception.AccountNotFoundException;
import com.ahmadyounes.minibanking.exception.UnauthorizedAccountAccessException;
import com.ahmadyounes.minibanking.exception.UserNotFoundException;
import com.ahmadyounes.minibanking.repository.AccountRepository;
import com.ahmadyounes.minibanking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private User owner;
    private Account account;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("john").build();
        account = Account.builder()
                .id(1L)
                .accountNumber("1234567890")
                .balance(BigDecimal.ZERO)
                .owner(owner)
                .build();
    }

    @Test
    void createAccount_generatesAccountForUser() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(owner));
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any())).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        AccountResponse response = accountService.createAccount("john");

        assertThat(response.accountNumber()).hasSize(10);
        assertThat(response.balance()).isEqualByComparingTo("0.00");
        assertThat(response.ownerUsername()).isEqualTo("john");
    }

    @Test
    void createAccount_throwsWhenUserNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.createAccount("missing"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("missing");
    }

    @Test
    void getAccountsForUser_returnsOwnedAccounts() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(owner));
        when(accountRepository.findByOwner(owner)).thenReturn(List.of(account));

        List<AccountResponse> accounts = accountService.getAccountsForUser("john");

        assertThat(accounts).hasSize(1);
        assertThat(accounts.get(0).accountNumber()).isEqualTo("1234567890");
    }

    @Test
    void getOwnedAccount_throwsWhenAccountNotFound() {
        when(accountRepository.findByAccountNumber("9999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getOwnedAccount("9999999999", "john"))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("9999999999");
    }

    @Test
    void getOwnedAccount_rejectsUnauthorizedAccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> accountService.getOwnedAccount("1234567890", "other-user"))
                .isInstanceOf(UnauthorizedAccountAccessException.class)
                .hasMessageContaining("1234567890");
    }
}
