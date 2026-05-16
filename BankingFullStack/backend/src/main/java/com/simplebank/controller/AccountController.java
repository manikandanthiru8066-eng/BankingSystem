package com.simplebank.controller;

import com.simplebank.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AccountController - the REST API Controller.
 *
 * @RestController = @Controller + @ResponseBody
 *   Automatically converts return values to JSON using Jackson library.
 *
 * @RequestMapping sets the base URL path for all endpoints in this class.
 * All endpoints here will start with /api/bank/...
 *
 * @CrossOrigin allows the frontend (HTML pages at a different port/origin)
 *   to call these APIs. Without this, browsers block the requests.
 */
@RestController
@RequestMapping("/api/bank")
@CrossOrigin(origins = "*") // Allow requests from any origin (tighten in production)
public class AccountController {

    @Autowired
    private BankService bankService;

    // =============================================
    //   POST /api/bank/create
    //   Creates a new bank account
    // =============================================

    /**
     * @PostMapping : handles HTTP POST requests
     * @RequestBody : reads the JSON body and maps it to a Map
     *
     * Example request body:
     * {
     *   "holderName": "Manikandan",
     *   "password": "mypassword",
     *   "initialDeposit": 1000
     * }
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createAccount(@RequestBody Map<String, Object> request) {
        String holderName = (String) request.get("holderName");
        String password = (String) request.get("password");
        double initialDeposit = Double.parseDouble(request.get("initialDeposit").toString());

        Map<String, Object> result = bankService.createAccount(holderName, password, initialDeposit);

        // Return 200 OK with the result JSON
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   POST /api/bank/login
    //   Authenticates a user
    // =============================================

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> request) {
        Long accountNumber = Long.parseLong(request.get("accountNumber").toString());
        String password = (String) request.get("password");

        Map<String, Object> result = bankService.login(accountNumber, password);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   POST /api/bank/deposit
    //   Deposits money into an account
    // =============================================

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, Object>> deposit(@RequestBody Map<String, Object> request) {
        Long accountNumber = Long.parseLong(request.get("accountNumber").toString());
        double amount = Double.parseDouble(request.get("amount").toString());

        Map<String, Object> result = bankService.deposit(accountNumber, amount);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   POST /api/bank/withdraw
    //   Withdraws money from an account
    // =============================================

    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, Object>> withdraw(@RequestBody Map<String, Object> request) {
        Long accountNumber = Long.parseLong(request.get("accountNumber").toString());
        double amount = Double.parseDouble(request.get("amount").toString());

        Map<String, Object> result = bankService.withdraw(accountNumber, amount);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   POST /api/bank/transfer
    //   Transfers money between two accounts
    // =============================================

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody Map<String, Object> request) {
        Long fromAccount = Long.parseLong(request.get("fromAccount").toString());
        Long toAccount = Long.parseLong(request.get("toAccount").toString());
        double amount = Double.parseDouble(request.get("amount").toString());

        Map<String, Object> result = bankService.transfer(fromAccount, toAccount, amount);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   GET /api/bank/history/{accountNumber}
    //   Returns the transaction history for an account
    // =============================================

    /**
     * @GetMapping : handles HTTP GET requests
     * @PathVariable : extracts the value from the URL path
     *
     * Example: GET /api/bank/history/1001
     * -> accountNumber = 1001
     */
    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<Map<String, Object>> getHistory(@PathVariable Long accountNumber) {
        Map<String, Object> result = bankService.getTransactionHistory(accountNumber);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   GET /api/bank/account/{accountNumber}
    //   Returns account details (balance, name, etc.)
    // =============================================

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<Map<String, Object>> getAccount(@PathVariable Long accountNumber) {
        Map<String, Object> result = bankService.getAccountDetails(accountNumber);
        return ResponseEntity.ok(result);
    }

    // =============================================
    //   GET /api/bank/accounts
    //   Returns all accounts (Admin use)
    // =============================================

    @GetMapping("/accounts")
    public ResponseEntity<?> getAllAccounts() {
        return ResponseEntity.ok(bankService.getAllAccounts());
    }
}
