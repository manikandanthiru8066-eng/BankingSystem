package com.simplebank.repository;

import com.simplebank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * AccountRepository - handles all database operations for Account.
 *
 * By extending JpaRepository<Account, Long>:
 *   - Account = the entity class
 *   - Long    = the type of the primary key
 *
 * Spring Data JPA automatically provides these methods for free:
 *   - save(account)         → INSERT or UPDATE
 *   - findById(id)          → SELECT by primary key
 *   - findAll()             → SELECT all
 *   - deleteById(id)        → DELETE by primary key
 *   - count()               → COUNT(*)
 *
 * @Repository marks this as a Spring-managed bean
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Spring Data JPA automatically generates the SQL from the method name:
     * "findByHolderName" → SELECT * FROM accounts WHERE holder_name = ?
     *
     * Returns Optional<Account> so the caller can handle "not found" cleanly
     * without null checks everywhere.
     */
    Optional<Account> findByHolderName(String holderName);

    /**
     * Custom JPQL query - fetch account WITH transactions in one DB round trip.
     * "LEFT JOIN FETCH" eagerly loads the transactions list even though
     * the relationship is declared LAZY. This avoids N+1 query problem
     * when we know we'll need the transaction history.
     */
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.transactions WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByIdWithTransactions(Long accountNumber);

    /**
     * Check if an account number exists - used to validate transfer targets.
     * Spring generates: SELECT COUNT(*) FROM accounts WHERE account_number = ?
     */
    boolean existsByAccountNumber(Long accountNumber);
}
