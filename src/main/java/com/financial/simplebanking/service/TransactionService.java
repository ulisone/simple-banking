package com.financial.simplebanking.service;

import com.financial.simplebanking.dto.TransactionHistoryResponse;
import com.financial.simplebanking.dto.TransferRequest;
import com.financial.simplebanking.exception.AccountNotFoundException;
import com.financial.simplebanking.exception.InsufficientFundsException;
import com.financial.simplebanking.model.Account;
import com.financial.simplebanking.model.Transaction;
import com.financial.simplebanking.model.User;
import com.financial.simplebanking.model.type.TransactionType;
import com.financial.simplebanking.repository.AccountRepository;
import com.financial.simplebanking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount, User user) {
        Account account = findAndValidateAccount(accountNumber, user);
        account.setBalance(account.getBalance().add(amount));

        Transaction transaction = Transaction.builder()
                .account(account)
                .transactionType(TransactionType.DEPOSIT)
                .amount(amount)
                .description("Deposit of " + amount)
                .build();
        
        transactionRepository.save(transaction);
        return accountRepository.save(account);
    }

    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount, User user) {
        Account account = findAndValidateAccount(accountNumber, user);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for this withdrawal.");
        }
        account.setBalance(account.getBalance().subtract(amount));

        Transaction transaction = Transaction.builder()
                .account(account)
                .transactionType(TransactionType.WITHDRAWAL)
                .amount(amount.negate())
                .description("Withdrawal of " + amount)
                .build();

        transactionRepository.save(transaction);
        return accountRepository.save(account);
    }

    @Transactional
    public void transfer(TransferRequest request, User user) {
        // Find and validate the source account
        Account fromAccount = findAndValidateAccount(request.getFromAccountNumber(), user);

        // Find the destination account
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Destination account not found with number: " + request.getToAccountNumber()));

        BigDecimal amount = request.getAmount();

        // Check for sufficient funds
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for this transfer.");
        }

        // Perform the transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        // Create transaction records
        Transaction fromTransaction = Transaction.builder()
                .account(fromAccount)
                .transactionType(TransactionType.TRANSFER)
                .amount(amount.negate()) // Represent transfer out as a negative amount
                .fromAccountNumber(request.getFromAccountNumber())
                .toAccountNumber(request.getToAccountNumber())
                .description("Transfer to " + request.getToAccountNumber())
                .build();

        Transaction toTransaction = Transaction.builder()
                .account(toAccount)
                .transactionType(TransactionType.TRANSFER)
                .amount(amount)
                .fromAccountNumber(request.getFromAccountNumber())
                .toAccountNumber(request.getToAccountNumber())
                .description("Transfer from " + request.getFromAccountNumber())
                .build();

        transactionRepository.save(fromTransaction);
        transactionRepository.save(toTransaction);
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }

    @Transactional(readOnly = true)
    public List<TransactionHistoryResponse> getTransactionHistory(String accountNumber, User user, LocalDateTime startDate, LocalDateTime endDate) {
        Account account = findAndValidateAccount(accountNumber, user);
        return transactionRepository.findByAccountIdAndTransactionDateBetween(account.getId(), startDate, endDate)
                .stream()
                .map(TransactionHistoryResponse::fromEntity)
                .collect(Collectors.toList());
    }

    private Account findAndValidateAccount(String accountNumber, User user) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new AccountNotFoundException("Account not found with number: " + accountNumber);
        }
        return account;
    }
}
