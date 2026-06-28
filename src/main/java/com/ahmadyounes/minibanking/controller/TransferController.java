package com.ahmadyounes.minibanking.controller;

import com.ahmadyounes.minibanking.dto.TransactionResponse;
import com.ahmadyounes.minibanking.dto.TransferRequest;
import com.ahmadyounes.minibanking.service.TransactionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    private final TransactionService transactionService;

    @PostMapping
    public TransactionResponse transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return transactionService.transfer(userDetails.getUsername(), request);
    }
}
