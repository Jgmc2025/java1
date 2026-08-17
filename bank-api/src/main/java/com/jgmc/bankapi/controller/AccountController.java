package com.jgmc.bankapi.controller;

import com.jgmc.bankapi.dto.*;
import com.jgmc.bankapi.model.Account;
import com.jgmc.bankapi.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Endpoints for managing bank accounts and transactions")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create a new bank account")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Account account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.fromEntity(account));
    }

    @GetMapping
    @Operation(summary = "List all accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<AccountResponse> accounts = accountService.getAll().stream()
                .map(AccountResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account details by ID")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable UUID id) {
        Account account = accountService.getById(id);
        return ResponseEntity.ok(AccountResponse.fromEntity(account));
    }

    @PostMapping("/{id}/deposit")
    @Operation(summary = "Deposit an amount into the account")
    public ResponseEntity<AccountResponse> deposit(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        Account account = accountService.deposit(id, request.amount());
        return ResponseEntity.ok(AccountResponse.fromEntity(account));
    }

    @PostMapping("/{id}/withdraw")
    @Operation(summary = "Withdraw an amount from the account")
    public ResponseEntity<AccountResponse> withdraw(@PathVariable UUID id, @Valid @RequestBody AmountRequest request) {
        Account account = accountService.withdraw(id, request.amount());
        return ResponseEntity.ok(AccountResponse.fromEntity(account));
    }

    @PostMapping("/{id}/transfer")
    @Operation(summary = "Transfer an amount to another account")
    public ResponseEntity<AccountResponse> transfer(@PathVariable UUID id, @Valid @RequestBody TransferRequest request) {
        Account account = accountService.transfer(id, request.toAccountNumber(), request.amount());
        return ResponseEntity.ok(AccountResponse.fromEntity(account));
    }

    @GetMapping("/{id}/statement")
    @Operation(summary = "Get the transaction statement for an account")
    public ResponseEntity<List<TransactionResponse>> getStatement(@PathVariable UUID id) {
        List<TransactionResponse> statement = accountService.getStatement(id).stream()
                .map(TransactionResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(statement);
    }
}
