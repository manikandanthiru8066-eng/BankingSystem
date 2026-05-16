package com.simplebank.repository;

import com.simplebank.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * TransactionRepository - handles DB operations for Transaction.
 *
 * Spring Data JPA reads the method names and builds the SQL automatically.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Fetch all transactions for a given account, newest first.
     *
     * Method name breakdown:
     *   findBy                   → SELECT ... WHERE
     *   Account_AccountNumber    → account.accountNumber (follows the FK)
     *   OrderBy                  → ORDER BY
     *   TransactionDate          → transaction_date column
     *   Desc                     → descending (newest first)
     *
     * SQL generated: SELECT * FROM transactions
     *                WHERE account_number = ?
     *                ORDER BY transaction_date DESC
     */
    List<Transaction> findByAccount_AccountNumberOrderByTransactionDateDesc(Long accountNumber);
}
