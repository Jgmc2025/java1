package bankapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import bankapi.model.Transaction;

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
