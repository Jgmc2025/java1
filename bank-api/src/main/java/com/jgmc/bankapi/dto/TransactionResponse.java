package com.jgmc.bankapi.dto;

import com.jgmc.bankapi.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String type,
        BigDecimal amount,
        LocalDateTime timestamp,
        String description
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getTimestamp(),
                transaction.getDescription()
        );
    }
}
