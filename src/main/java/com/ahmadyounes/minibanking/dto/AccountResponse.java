package com.ahmadyounes.minibanking.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        String accountNumber,
        BigDecimal balance,
        String ownerUsername,
        Instant createdAt
) {
}
