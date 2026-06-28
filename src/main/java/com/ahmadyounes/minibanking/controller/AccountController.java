package com.ahmadyounes.minibanking.controller;

import com.ahmadyounes.minibanking.dto.AccountResponse;
import com.ahmadyounes.minibanking.dto.AmountRequest;
import com.ahmadyounes.minibanking.dto.TransactionResponse;
import com.ahmadyounes.minibanking.service.AccountService;
import com.ahmadyounes.minibanking.service.TransactionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@AuthenticationPrincipal UserDetails userDetails) {
        return accountService.createAccount(userDetails.getUsername());
    }

    @GetMapping
    public List<AccountResponse> listAccounts(@AuthenticationPrincipal UserDetails userDetails) {
        return accountService.getAccountsForUser(userDetails.getUsername());
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getAccount(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return accountService.getAccount(accountNumber, userDetails.getUsername());
    }

    @PostMapping("/{accountNumber}/deposit")
    public TransactionResponse deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody AmountRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return transactionService.deposit(accountNumber, userDetails.getUsername(), request);
    }

    @PostMapping("/{accountNumber}/withdraw")
    public TransactionResponse withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody AmountRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return transactionService.withdraw(accountNumber, userDetails.getUsername(), request);
    }

    @GetMapping("/{accountNumber}/transactions")
    public Page<TransactionResponse> getTransactions(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable
    ) {
        return transactionService.getTransactionHistory(accountNumber, userDetails.getUsername(), pageable);
    }
}
