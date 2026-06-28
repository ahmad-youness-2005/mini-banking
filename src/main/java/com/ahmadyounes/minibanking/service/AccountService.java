package com.ahmadyounes.minibanking.service;

import com.ahmadyounes.minibanking.dto.AccountResponse;
import com.ahmadyounes.minibanking.entity.Account;
import com.ahmadyounes.minibanking.entity.User;
import com.ahmadyounes.minibanking.exception.AccountNotFoundException;
import com.ahmadyounes.minibanking.exception.UnauthorizedAccountAccessException;
import com.ahmadyounes.minibanking.exception.UserNotFoundException;
import com.ahmadyounes.minibanking.repository.AccountRepository;
import com.ahmadyounes.minibanking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountResponse createAccount(String username) {
        User owner = requireUser(username);

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .balance(BigDecimal.ZERO)
                .owner(owner)
                .build();

        accountRepository.save(account);
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsForUser(String username) {
        User owner = requireUser(username);

        return accountRepository.findByOwner(owner).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber, String username) {
        Account account = getOwnedAccount(accountNumber, username);
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public Account getOwnedAccount(String accountNumber, String username) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        if (!account.getOwner().getUsername().equals(username)) {
            throw new UnauthorizedAccountAccessException(accountNumber);
        }

        return account;
    }

    @Transactional(readOnly = true)
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                account.getBalance(),
                account.getOwner().getUsername(),
                account.getCreatedAt()
        );
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = String.format("%010d", RANDOM.nextLong(10_000_000_000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
