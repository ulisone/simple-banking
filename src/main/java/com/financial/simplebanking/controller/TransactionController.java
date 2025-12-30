package com.financial.simplebanking.controller;

import com.financial.simplebanking.dto.AccountResponse;
import com.financial.simplebanking.dto.TransactionHistoryResponse;
import com.financial.simplebanking.dto.TransactionRequest;
import com.financial.simplebanking.dto.TransferRequest;
import com.financial.simplebanking.model.Account;
import com.financial.simplebanking.model.User;
import com.financial.simplebanking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal User user) {
        Account updatedAccount = transactionService.deposit(accountNumber, request.getAmount(), user);
        return ResponseEntity.ok(AccountResponse.fromEntity(updatedAccount));
    }

    @PostMapping("/{accountNumber}/withdrawal")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal User user) {
        Account updatedAccount = transactionService.withdraw(accountNumber, request.getAmount(), user);
        return ResponseEntity.ok(AccountResponse.fromEntity(updatedAccount));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal User user) {
        transactionService.transfer(request, user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<TransactionHistoryResponse>> getTransactionHistory(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        // Set default date range if not provided
        LocalDateTime end = (endDate == null) ? LocalDateTime.now() : endDate;
        LocalDateTime start = (startDate == null) ? end.minusDays(30) : startDate;

        List<TransactionHistoryResponse> history = transactionService.getTransactionHistory(accountNumber, user, start, end);
        return ResponseEntity.ok(history);
    }
}
