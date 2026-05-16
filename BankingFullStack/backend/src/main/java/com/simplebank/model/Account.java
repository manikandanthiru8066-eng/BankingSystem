package com.simplebank.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Account Entity - represents the "accounts" table in MySQL.
 *
 * @Entity  : tells JPA this class maps to a database table
 * @Table   : specifies the exact table name
 * @Id     : marks the primary key
 * @GeneratedValue : auto-increment strategy (MySQL auto generates the ID)
 */
@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_number")
    private Long accountNumber;

    // @Column maps this field to a database column
    @NotBlank(message = "Holder name is required")
    @Column(name = "holder_name", nullable = false)
    private String holderName;

    // Password stored as BCrypt hash (never store plain text passwords!)
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @PositiveOrZero(message = "Balance cannot be negative")
    @Column(name = "balance", nullable = false)
    private double balance;

    // Store when the account was created
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * @OneToMany : one account can have many transactions
     * mappedBy = "account" means the "account" field in Transaction owns the relationship
     * cascade = ALL means saving/deleting an account cascades to its transactions
     * fetch = LAZY means transactions are NOT loaded from DB unless we explicitly call getTransactions()
     *         (this avoids loading all transactions every time we load an account - performance!)
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("transactionDate DESC")
    private List<Transaction> transactions = new ArrayList<>();

    // Constructor used when creating a brand new account
    public Account(String holderName, String passwordHash, double initialDeposit) {
        this.holderName = holderName;
        this.passwordHash = passwordHash;
        this.balance = initialDeposit;
        this.createdAt = LocalDateTime.now();
    }

    // Called by JPA before this entity is first saved to DB
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
