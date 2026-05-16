package com.simplebank.service;

import com.simplebank.model.Account;
import com.simplebank.model.Transaction;
import com.simplebank.repository.AccountRepository;
import com.simplebank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BankService - the Service Layer.
 *
 * This is where all the banking business logic lives, just like in your
 * original BankService.java. The difference is:
 *   - @Service  : Spring manages this as a singleton bean
 *   - @Transactional : wraps methods in a DB transaction so if something
 *                      fails mid-way (e.g. during transfer), the DB rolls back
 *   - Data goes to MySQL via AccountRepository, not a text file
 */
@Service
public class BankService {

    // Spring injects these automatically - no need to use "new"
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // BCrypt from SecurityConfig

    // =============================================
    //   CREATE ACCOUNT
    // =============================================

    @Transactional
    public Map<String, Object> createAccount(String holderName, String password, double initialDeposit) {
        Map<String, Object> result = new HashMap<>();

        if (initialDeposit < 500) {
            result.put("success", false);
            result.put("message", "Minimum initial deposit is Rs.500");
            return result;
        }

        if (holderName == null || holderName.trim().isEmpty()) {
            result.put("success", false);
            result.put("message", "Holder name cannot be empty");
            return result;
        }

        // Hash the password using BCrypt before saving to database
        String hashedPassword = passwordEncoder.encode(password);

        // Create and save the account entity to MySQL
        Account account = new Account(holderName.trim(), hashedPassword, initialDeposit);
        account = accountRepository.save(account); // JPA runs: INSERT INTO accounts ...

        // Record the opening deposit as the first transaction
        Transaction openingTx = new Transaction(
                account, Transaction.Type.DEPOSIT, initialDeposit,
                "Account opened with initial deposit", initialDeposit
        );
        transactionRepository.save(openingTx);

        result.put("success", true);
        result.put("message", "Account created successfully!");
        result.put("accountNumber", account.getAccountNumber());
        result.put("holderName", account.getHolderName());
        result.put("balance", account.getBalance());
        return result;
    }

    // =============================================
    //   LOGIN
    // =============================================

    public Map<String, Object> login(Long accountNumber, String password) {
        Map<String, Object> result = new HashMap<>();

        // JPA runs: SELECT * FROM accounts WHERE account_number = ?
        Optional<Account> optionalAccount = accountRepository.findById(accountNumber);

        if (optionalAccount.isEmpty()) {
            result.put("success", false);
            result.put("message", "Account not found.");
            return result;
        }

        Account account = optionalAccount.get();

        // BCrypt matches entered password against stored hash
        if (!passwordEncoder.matches(password, account.getPasswordHash())) {
            result.put("success", false);
            result.put("message", "Incorrect password.");
            return result;
        }

        result.put("success", true);
        result.put("message", "Login successful!");
        result.put("accountNumber", account.getAccountNumber());
        result.put("holderName", account.getHolderName());
        result.put("balance", account.getBalance());
        return result;
    }

    // =============================================
    //   DEPOSIT
    // =============================================

    @Transactional
    public Map<String, Object> deposit(Long accountNumber, double amount) {
        Map<String, Object> result = new HashMap<>();

        if (amount <= 0) {
            result.put("success", false);
            result.put("message", "Please enter a valid deposit amount.");
            return result;
        }

        Optional<Account> optionalAccount = accountRepository.findById(accountNumber);
        if (optionalAccount.isEmpty()) {
            result.put("success", false);
            result.put("message", "Account not found.");
            return result;
        }

        Account account = optionalAccount.get();
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account); // JPA runs: UPDATE accounts SET balance = ? WHERE account_number = ?

        Transaction tx = new Transaction(
                account, Transaction.Type.DEPOSIT, amount,
                "Cash deposit", account.getBalance()
        );
        transactionRepository.save(tx);

        result.put("success", true);
        result.put("message", "Rs." + amount + " deposited successfully.");
        result.put("newBalance", account.getBalance());
        return result;
    }

    // =============================================
    //   WITHDRAW
    // =============================================

    @Transactional
    public Map<String, Object> withdraw(Long accountNumber, double amount) {
        Map<String, Object> result = new HashMap<>();

        if (amount <= 0) {
            result.put("success", false);
            result.put("message", "Please enter a valid withdrawal amount.");
            return result;
        }

        Optional<Account> optionalAccount = accountRepository.findById(accountNumber);
        if (optionalAccount.isEmpty()) {
            result.put("success", false);
            result.put("message", "Account not found.");
            return result;
        }

        Account account = optionalAccount.get();

        if (amount > account.getBalance()) {
            result.put("success", false);
            result.put("message", "Insufficient balance. Current balance: Rs." + account.getBalance());
            return result;
        }

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        Transaction tx = new Transaction(
                account, Transaction.Type.WITHDRAWAL, amount,
                "Cash withdrawal", account.getBalance()
        );
        transactionRepository.save(tx);

        result.put("success", true);
        result.put("message", "Rs." + amount + " withdrawn successfully.");
        result.put("newBalance", account.getBalance());
        return result;
    }

    // =============================================
    //   TRANSFER
    // =============================================

    @Transactional  // If anything fails, both account updates are rolled back!
    public Map<String, Object> transfer(Long fromAccNum, Long toAccNum, double amount) {
        Map<String, Object> result = new HashMap<>();

        if (fromAccNum.equals(toAccNum)) {
            result.put("success", false);
            result.put("message", "Cannot transfer to the same account.");
            return result;
        }

        if (amount <= 0) {
            result.put("success", false);
            result.put("message", "Please enter a valid transfer amount.");
            return result;
        }

        Optional<Account> senderOpt = accountRepository.findById(fromAccNum);
        Optional<Account> receiverOpt = accountRepository.findById(toAccNum);

        if (senderOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Sender account not found.");
            return result;
        }

        if (receiverOpt.isEmpty()) {
            result.put("success", false);
            result.put("message", "Recipient account " + toAccNum + " not found.");
            return result;
        }

        Account sender = senderOpt.get();
        Account receiver = receiverOpt.get();

        if (amount > sender.getBalance()) {
            result.put("success", false);
            result.put("message", "Insufficient balance for transfer.");
            return result;
        }

        // Deduct from sender
        sender.setBalance(sender.getBalance() - amount);
        accountRepository.save(sender);

        // Credit to receiver
        receiver.setBalance(receiver.getBalance() + amount);
        accountRepository.save(receiver);

        // Record transaction for sender
        Transaction txOut = new Transaction(
                sender, Transaction.Type.TRANSFER_OUT, amount,
                "Transferred to Account " + toAccNum, sender.getBalance()
        );
        transactionRepository.save(txOut);

        // Record transaction for receiver
        Transaction txIn = new Transaction(
                receiver, Transaction.Type.TRANSFER_IN, amount,
                "Received from Account " + fromAccNum, receiver.getBalance()
        );
        transactionRepository.save(txIn);

        result.put("success", true);
        result.put("message", "Rs." + amount + " transferred to Account " + toAccNum + " successfully.");
        result.put("newBalance", sender.getBalance());
        return result;
    }

    // =============================================
    //   TRANSACTION HISTORY
    // =============================================

    public Map<String, Object> getTransactionHistory(Long accountNumber) {
        Map<String, Object> result = new HashMap<>();

        Optional<Account> optionalAccount = accountRepository.findById(accountNumber);
        if (optionalAccount.isEmpty()) {
            result.put("success", false);
            result.put("message", "Account not found.");
            return result;
        }

        // Repository method generates: SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC
        List<Transaction> transactions = transactionRepository
                .findByAccount_AccountNumberOrderByTransactionDateDesc(accountNumber);

        result.put("success", true);
        result.put("holderName", optionalAccount.get().getHolderName());
        result.put("balance", optionalAccount.get().getBalance());
        result.put("transactions", transactions);
        return result;
    }

    // =============================================
    //   GET ACCOUNT DETAILS
    // =============================================

    public Map<String, Object> getAccountDetails(Long accountNumber) {
        Map<String, Object> result = new HashMap<>();

        Optional<Account> optionalAccount = accountRepository.findById(accountNumber);
        if (optionalAccount.isEmpty()) {
            result.put("success", false);
            result.put("message", "Account not found.");
            return result;
        }

        Account account = optionalAccount.get();
        result.put("success", true);
        result.put("accountNumber", account.getAccountNumber());
        result.put("holderName", account.getHolderName());
        result.put("balance", account.getBalance());
        result.put("createdAt", account.getCreatedAt());
        return result;
    }

    // =============================================
    //   GET ALL ACCOUNTS (Admin view)
    // =============================================

    public List<Account> getAllAccounts() {
        return accountRepository.findAll(); // SELECT * FROM accounts
    }
}
