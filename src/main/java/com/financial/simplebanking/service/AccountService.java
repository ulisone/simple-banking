package com.financial.simplebanking.service;

import com.financial.simplebanking.dto.AccountResponse;
import com.financial.simplebanking.dto.CreateAccountRequest;
import com.financial.simplebanking.exception.AccountNotFoundException;
import com.financial.simplebanking.model.Account;
import com.financial.simplebanking.model.User;
import com.financial.simplebanking.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<AccountResponse> getUserAccounts(User user) {
        return accountRepository.findAllByUser(user).stream()
                .map(AccountResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountDetails(String accountNumber, User user) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));

        if (!account.getUser().getId().equals(user.getId())) {
            // For security reasons, throw the same exception to not reveal the existence of the account
            throw new AccountNotFoundException("Account not found with number: " + accountNumber);
        }

        return AccountResponse.fromEntity(account);
    }

    @Transactional
    public AccountResponse createAccount(User user, CreateAccountRequest request) {
        // If the user wants to set this new account as primary,
        // we first need to unset any existing primary account.
        if (request.isPrimary()) {
            accountRepository.findAllByUser(user).forEach(account -> {
                if (account.isPrimary()) {
                    account.setPrimary(false);
                    accountRepository.save(account);
                }
            });
        }

        Account newAccount = Account.builder()
                .user(user)
                .accountNumber(generateUniqueAccountNumber())
                .balance(BigDecimal.ZERO)
                .isPrimary(request.isPrimary())
                .build();

        // If this is the very first account for the user, make it primary regardless of the request.
        if (accountRepository.findAllByUser(user).isEmpty()) {
            newAccount.setPrimary(true);
        }

        Account savedAccount = accountRepository.save(newAccount);
        return AccountResponse.fromEntity(savedAccount);
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            long number = ThreadLocalRandom.current().nextLong(100_000_0000L, 1000_000_0000L);
            accountNumber = "110-" + (number / 1000000) + "-" + (number % 1000000);
        } while (accountRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }
}
