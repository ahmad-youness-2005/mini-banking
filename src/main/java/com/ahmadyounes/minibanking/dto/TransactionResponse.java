package com.ahmadyounes.minibanking.dto;

import com.ahmadyounes.minibanking.entity.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String accountNumber,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String relatedAccountNumber,
        String description,
        Instant timestamp
) {
}
