package com.jgmc.bankapi.service;

import com.jgmc.bankapi.dto.CreateAccountRequest;
import com.jgmc.bankapi.exception.AccountNotFoundException;
import com.jgmc.bankapi.exception.InsufficientBalanceException;
import com.jgmc.bankapi.model.Account;
import com.jgmc.bankapi.model.Transaction;
import com.jgmc.bankapi.repository.AccountRepository;
import com.jgmc.bankapi.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Account createAccount(CreateAccountRequest request) {
        Account account = new Account();
        account.setOwnerName(request.ownerName());
        account.setBalance(request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO);
        return accountRepository.save(account);
    }

    public Account getById(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id.toString()));
    }

    public Account getByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    @Transactional
    public Account deposit(UUID accountId, BigDecimal amount) {
        Account account = getById(accountId);
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        registerTransaction(account.getId(), null, Transaction.TransactionType.DEPOSIT,
                amount, "Deposit into account " + account.getAccountNumber());

        return account;
    }

    @Transactional
    public Account withdraw(UUID accountId, BigDecimal amount) {
        Account account = getById(accountId);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(account.getAccountNumber());
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        registerTransaction(account.getId(), null, Transaction.TransactionType.WITHDRAWAL,
                amount, "Withdrawal from account " + account.getAccountNumber());

        return account;
    }

    @Transactional
    public Account transfer(UUID fromAccountId, String toAccountNumber, BigDecimal amount) {
        Account fromAccount = getById(fromAccountId);
        Account toAccount = getByAccountNumber(toAccountNumber);

        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(fromAccount.getAccountNumber());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        registerTransaction(fromAccount.getId(), toAccount.getId(), Transaction.TransactionType.TRANSFER_SENT,
                amount, "Transfer to " + toAccount.getAccountNumber());

        registerTransaction(toAccount.getId(), fromAccount.getId(), Transaction.TransactionType.TRANSFER_RECEIVED,
                amount, "Transfer received from " + fromAccount.getAccountNumber());

        return fromAccount;
    }

    public List<Transaction> getStatement(UUID accountId) {
        // Ensures the account exists before returning its statement
        getById(accountId);
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId);
    }

    private void registerTransaction(UUID accountId, UUID relatedAccountId,
                                      Transaction.TransactionType type,
                                      BigDecimal amount, String description) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setRelatedAccountId(relatedAccountId);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transactionRepository.save(transaction);
    }
}
