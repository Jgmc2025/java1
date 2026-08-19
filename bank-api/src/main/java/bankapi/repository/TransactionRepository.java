package bankapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import bankapi.model.Transaction;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findByAccountIdOrderByTimestampDesc(UUID accountId);
}
