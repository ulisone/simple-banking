package com.financial.simplebanking.repository;

import com.financial.simplebanking.model.Account;
import com.financial.simplebanking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Finds an account by its account number.
     * @param accountNumber the account number to search for
     * @return an Optional containing the account if found, or empty otherwise
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Finds all accounts owned by a specific user.
     * @param user the user who owns the accounts
     * @return a list of accounts
     */
    List<Account> findAllByUser(User user);
}
