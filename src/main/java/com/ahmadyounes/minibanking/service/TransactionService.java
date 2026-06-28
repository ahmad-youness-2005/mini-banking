package com.ahmadyounes.minibanking.service;

import com.ahmadyounes.minibanking.dto.AmountRequest;
import com.ahmadyounes.minibanking.dto.TransactionResponse;
import com.ahmadyounes.minibanking.dto.TransferRequest;
import com.ahmadyounes.minibanking.entity.Account;
import com.ahmadyounes.minibanking.entity.Transaction;
import com.ahmadyounes.minibanking.entity.TransactionType;
import com.ahmadyounes.minibanking.exception.InsufficientFundsException;
import com.ahmadyounes.minibanking.exception.InvalidTransferException;
import com.ahmadyounes.minibanking.repository.AccountRepository;
import com.ahmadyounes.minibanking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    @Transactional
    public TransactionResponse deposit(String accountNumber, String username, AmountRequest request) {
        Account account = accountService.getOwnedAccount(accountNumber, username);
        account.setBalance(account.getBalance().add(request.amount()));
        accountRepository.save(account);
        return saveTransaction(account, TransactionType.DEPOSIT, request.amount(), null, request.description());
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, String username, AmountRequest request) {
        Account account = accountService.getOwnedAccount(accountNumber, username);
        ensureSufficientFunds(account, request.amount());
        account.setBalance(account.getBalance().subtract(request.amount()));
        accountRepository.save(account);
        return saveTransaction(account, TransactionType.WITHDRAW, request.amount(), null, request.description());
    }

    @Transactional
    public TransactionResponse transfer(String username, TransferRequest request) {
        if (request.fromAccountNumber().equals(request.toAccountNumber())) {
            throw new InvalidTransferException("Cannot transfer to the same account");
        }

        Account fromAccount = accountService.getOwnedAccount(request.fromAccountNumber(), username);
        Account toAccount = accountService.getAccountByNumber(request.toAccountNumber());

        ensureSufficientFunds(fromAccount, request.amount());

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.amount()));
        toAccount.setBalance(toAccount.getBalance().add(request.amount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        saveTransaction(
                fromAccount,
                TransactionType.TRANSFER_OUT,
                request.amount(),
                toAccount.getAccountNumber(),
                request.description()
        );

        return saveTransaction(
                toAccount,
                TransactionType.TRANSFER_IN,
                request.amount(),
                fromAccount.getAccountNumber(),
                request.description()
        );
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(String accountNumber, String username, Pageable pageable) {
        Account account = accountService.getOwnedAccount(accountNumber, username);
        return transactionRepository.findByAccountOrderByTimestampDesc(account, pageable)
                .map(this::toResponse);
    }

    private void ensureSufficientFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
    }

    private TransactionResponse saveTransaction(
            Account account,
            TransactionType type,
            BigDecimal amount,
            String relatedAccountNumber,
            String description
    ) {
        Transaction transaction = Transaction.builder()
                .account(account)
                .type(type)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .relatedAccountNumber(relatedAccountNumber)
                .description(description)
                .build();

        transactionRepository.save(transaction);
        return toResponse(transaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getAccountNumber(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceAfter(),
                transaction.getRelatedAccountNumber(),
                transaction.getDescription(),
                transaction.getTimestamp()
        );
    }
}
