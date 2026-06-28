package com.ahmadyounes.minibanking.service;

import com.ahmadyounes.minibanking.dto.AmountRequest;
import com.ahmadyounes.minibanking.dto.TransferRequest;
import com.ahmadyounes.minibanking.entity.Account;
import com.ahmadyounes.minibanking.entity.TransactionType;
import com.ahmadyounes.minibanking.entity.User;
import com.ahmadyounes.minibanking.exception.AccountNotFoundException;
import com.ahmadyounes.minibanking.exception.InsufficientFundsException;
import com.ahmadyounes.minibanking.exception.InvalidTransferException;
import com.ahmadyounes.minibanking.exception.UnauthorizedAccountAccessException;
import com.ahmadyounes.minibanking.repository.AccountRepository;
import com.ahmadyounes.minibanking.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransactionService transactionService;

    private User owner;
    private Account account;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("john").build();
        account = Account.builder()
                .id(1L)
                .accountNumber("1234567890")
                .balance(new BigDecimal("100.00"))
                .owner(owner)
                .build();
    }

    @Test
    void deposit_increasesBalance() {
        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AmountRequest request = new AmountRequest(new BigDecimal("50.00"), "Salary");

        var response = transactionService.deposit("1234567890", "john", request);

        assertThat(account.getBalance()).isEqualByComparingTo("150.00");
        assertThat(response.type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(response.amount()).isEqualByComparingTo("50.00");
        assertThat(response.balanceAfter()).isEqualByComparingTo("150.00");
    }

    @Test
    void withdraw_successfullyDecreasesBalance() {
        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AmountRequest request = new AmountRequest(new BigDecimal("40.00"), "ATM");

        var response = transactionService.withdraw("1234567890", "john", request);

        assertThat(account.getBalance()).isEqualByComparingTo("60.00");
        assertThat(response.type()).isEqualTo(TransactionType.WITHDRAW);
    }

    @Test
    void withdraw_throwsWhenInsufficientFunds() {
        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);

        AmountRequest request = new AmountRequest(new BigDecimal("200.00"), "ATM");

        assertThatThrownBy(() -> transactionService.withdraw("1234567890", "john", request))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void transfer_movesFundsBetweenAccounts() {
        Account toAccount = Account.builder()
                .id(2L)
                .accountNumber("0987654321")
                .balance(new BigDecimal("20.00"))
                .owner(User.builder().username("jane").build())
                .build();

        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);
        when(accountService.getAccountByNumber("0987654321")).thenReturn(toAccount);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TransferRequest request = new TransferRequest(
                "1234567890",
                "0987654321",
                new BigDecimal("30.00"),
                "Rent"
        );

        var response = transactionService.transfer("john", request);

        assertThat(account.getBalance()).isEqualByComparingTo("70.00");
        assertThat(toAccount.getBalance()).isEqualByComparingTo("50.00");
        assertThat(response.type()).isEqualTo(TransactionType.TRANSFER_IN);
        verify(accountRepository).save(account);
        verify(accountRepository).save(toAccount);
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void transfer_throwsWhenInsufficientFunds() {
        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);
        when(accountService.getAccountByNumber("0987654321")).thenReturn(
                Account.builder().accountNumber("0987654321").balance(BigDecimal.ZERO).build()
        );

        TransferRequest request = new TransferRequest(
                "1234567890",
                "0987654321",
                new BigDecimal("150.00"),
                "Rent"
        );

        assertThatThrownBy(() -> transactionService.transfer("john", request))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void transfer_throwsWhenDestinationAccountNotFound() {
        when(accountService.getOwnedAccount("1234567890", "john")).thenReturn(account);
        when(accountService.getAccountByNumber("9999999999"))
                .thenThrow(new AccountNotFoundException("9999999999"));

        TransferRequest request = new TransferRequest(
                "1234567890",
                "9999999999",
                new BigDecimal("10.00"),
                "Payment"
        );

        assertThatThrownBy(() -> transactionService.transfer("john", request))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("9999999999");
    }

    @Test
    void deposit_rejectsUnauthorizedAccountAccess() {
        when(accountService.getOwnedAccount("1234567890", "other-user"))
                .thenThrow(new UnauthorizedAccountAccessException("1234567890"));

        AmountRequest request = new AmountRequest(new BigDecimal("50.00"), "Salary");

        assertThatThrownBy(() -> transactionService.deposit("1234567890", "other-user", request))
                .isInstanceOf(UnauthorizedAccountAccessException.class);
    }

    @Test
    void transfer_rejectsSameAccount() {
        TransferRequest request = new TransferRequest(
                "1234567890",
                "1234567890",
                new BigDecimal("10.00"),
                "Invalid"
        );

        assertThatThrownBy(() -> transactionService.transfer("john", request))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("same account");
    }
}
