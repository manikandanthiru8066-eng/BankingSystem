package com.simplebank.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Transaction Entity - represents the "transactions" table in MySQL.
 *
 * Each transaction belongs to exactly ONE account (Many-to-One relationship).
 */
@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
public class Transaction {

    /**
     * Enum to categorize the type of transaction.
     * @Enumerated(STRING) tells JPA to store "DEPOSIT" as text, not a number.
     * This makes the database readable without needing to look up codes.
     */
    public enum Type {
        DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @ManyToOne : many transactions belong to one account
     * @JoinColumn : the foreign key column in the transactions table
     * fetch = LAZY : don't auto-load the full Account object for each transaction
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_number", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private Type type;

    @Column(name = "amount", nullable = false)
    private double amount;

    @Column(name = "description")
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    // Balance after this transaction (useful for account statement)
    @Column(name = "balance_after")
    private double balanceAfter;

    // Constructor for creating a new transaction
    public Transaction(Account account, Type type, double amount, String description, double balanceAfter) {
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.balanceAfter = balanceAfter;
        this.transactionDate = LocalDateTime.now();
    }

    // Set timestamp before persisting if not set
    @PrePersist
    protected void onCreate() {
        if (transactionDate == null) {
            transactionDate = LocalDateTime.now();
        }
    }
}
