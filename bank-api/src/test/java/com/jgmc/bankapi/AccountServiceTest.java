package com.jgmc.bankapi;

import com.jgmc.bankapi.dto.CreateAccountRequest;
import com.jgmc.bankapi.exception.InsufficientBalanceException;
import com.jgmc.bankapi.model.Account;
import com.jgmc.bankapi.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    private Account accountA;
    private Account accountB;

    @BeforeEach
    void setUp() {
        accountA = accountService.createAccount(
                new CreateAccountRequest("Alice", new BigDecimal("100.00")));
        accountB = accountService.createAccount(
                new CreateAccountRequest("Bob", new BigDecimal("50.00")));
    }

    @Test
    void shouldCreateAccountWithInitialBalance() {
        assertEquals(new BigDecimal("100.00"), accountA.getBalance());
        assertNotNull(accountA.getAccountNumber());
    }

    @Test
    void shouldDepositSuccessfully() {
        Account updated = accountService.deposit(accountA.getId(), new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), updated.getBalance());
    }

    @Test
    void shouldWithdrawSuccessfully() {
        Account updated = accountService.withdraw(accountA.getId(), new BigDecimal("30.00"));
        assertEquals(new BigDecimal("70.00"), updated.getBalance());
    }

    @Test
    void shouldThrowWhenWithdrawingMoreThanBalance() {
        assertThrows(InsufficientBalanceException.class, () ->
                accountService.withdraw(accountA.getId(), new BigDecimal("1000.00")));
    }

    @Test
    void shouldTransferBetweenAccounts() {
        accountService.transfer(accountA.getId(), accountB.getAccountNumber(), new BigDecimal("40.00"));

        Account refreshedA = accountService.getById(accountA.getId());
        Account refreshedB = accountService.getById(accountB.getId());

        assertEquals(new BigDecimal("60.00"), refreshedA.getBalance());
        assertEquals(new BigDecimal("90.00"), refreshedB.getBalance());
    }

    @Test
    void shouldThrowWhenTransferExceedsBalance() {
        assertThrows(InsufficientBalanceException.class, () ->
                accountService.transfer(accountA.getId(), accountB.getAccountNumber(), new BigDecimal("999.00")));
    }

    @Test
    void statementShouldReflectTransactions() {
        accountService.deposit(accountA.getId(), new BigDecimal("20.00"));
        accountService.withdraw(accountA.getId(), new BigDecimal("10.00"));

        assertEquals(2, accountService.getStatement(accountA.getId()).size());
    }
}
