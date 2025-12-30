package com.financial.simplebanking.dto;

import com.financial.simplebanking.model.Transaction;
import com.financial.simplebanking.model.type.TransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class TransactionHistoryResponse {
    private TransactionType transactionType;
    private BigDecimal amount;
    private String fromAccountNumber;
    private String toAccountNumber;
    private String description;
    private LocalDateTime transactionDate;

    public static TransactionHistoryResponse fromEntity(Transaction transaction) {
        return TransactionHistoryResponse.builder()
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .fromAccountNumber(transaction.getFromAccountNumber())
                .toAccountNumber(transaction.getToAccountNumber())
                .description(transaction.getDescription())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
