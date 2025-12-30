package com.financial.simplebanking.controller;

import com.financial.simplebanking.dto.AccountResponse;
import com.financial.simplebanking.dto.CreateAccountRequest;
import com.financial.simplebanking.model.User;
import com.financial.simplebanking.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @AuthenticationPrincipal User user,
            @RequestBody CreateAccountRequest request) {
        AccountResponse newAccount = accountService.createAccount(user, request);
        return new ResponseEntity<>(newAccount, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getUserAccounts(@AuthenticationPrincipal User user) {
        List<AccountResponse> accounts = accountService.getUserAccounts(user);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccountDetails(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal User user) {
        AccountResponse account = accountService.getAccountDetails(accountNumber, user);
        return ResponseEntity.ok(account);
    }
}
