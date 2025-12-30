package com.financial.simplebanking.dto;

import com.financial.simplebanking.model.Account;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AccountResponse {
    private String accountNumber;
    private BigDecimal balance;
    private boolean isPrimary;
    private String ownerName;

    public static AccountResponse fromEntity(Account account) {
        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .isPrimary(account.isPrimary())
                .ownerName(account.getUser().getFullName())
                .build();
    }
}
