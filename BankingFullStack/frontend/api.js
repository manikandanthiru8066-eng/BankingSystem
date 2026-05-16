/**
 * api.js - Frontend API Client
 *
 * This file contains all the fetch() calls to the Spring Boot REST API.
 * Each function maps to one endpoint in AccountController.java.
 *
 * BASE_URL points to the Spring Boot server running at http://localhost:8080
 */

const API = (() => {

    const BASE_URL = 'http://localhost:8080/api/bank';

    /**
     * Generic POST request helper.
     * fetch() is the modern browser API for HTTP requests.
     * We send JSON in the request body and expect JSON back.
     *
     * @param {string} endpoint - path like '/login'
     * @param {object} body     - JavaScript object, converted to JSON string
     */
    async function post(endpoint, body) {
        const response = await fetch(BASE_URL + endpoint, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'   // tells server we're sending JSON
            },
            body: JSON.stringify(body)               // convert JS object → JSON string
        });
        return response.json();                      // parse JSON response → JS object
    }

    /**
     * Generic GET request helper.
     *
     * @param {string} endpoint - path like '/history/1001'
     */
    async function get(endpoint) {
        const response = await fetch(BASE_URL + endpoint, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return response.json();
    }

    // =============================================
    //   Public API methods (exposed to HTML pages)
    // =============================================

    /**
     * POST /api/bank/create
     * Creates a new bank account.
     *
     * @param {string} holderName
     * @param {string} password
     * @param {number} initialDeposit
     */
    async function createAccount(holderName, password, initialDeposit) {
        return post('/create', { holderName, password, initialDeposit });
    }

    /**
     * POST /api/bank/login
     * Authenticates the user.
     *
     * @param {number} accountNumber
     * @param {string} password
     */
    async function login(accountNumber, password) {
        return post('/login', { accountNumber, password });
    }

    /**
     * POST /api/bank/deposit
     * Deposits money into an account.
     *
     * @param {number} accountNumber
     * @param {number} amount
     */
    async function deposit(accountNumber, amount) {
        return post('/deposit', { accountNumber, amount });
    }

    /**
     * POST /api/bank/withdraw
     * Withdraws money from an account.
     *
     * @param {number} accountNumber
     * @param {number} amount
     */
    async function withdraw(accountNumber, amount) {
        return post('/withdraw', { accountNumber, amount });
    }

    /**
     * POST /api/bank/transfer
     * Transfers money between two accounts.
     *
     * @param {number} fromAccount
     * @param {number} toAccount
     * @param {number} amount
     */
    async function transfer(fromAccount, toAccount, amount) {
        return post('/transfer', { fromAccount, toAccount, amount });
    }

    /**
     * GET /api/bank/history/{accountNumber}
     * Returns transaction history for an account.
     *
     * @param {number} accountNumber
     */
    async function getHistory(accountNumber) {
        return get('/history/' + accountNumber);
    }

    /**
     * GET /api/bank/account/{accountNumber}
     * Returns account details.
     *
     * @param {number} accountNumber
     */
    async function getAccountDetails(accountNumber) {
        return get('/account/' + accountNumber);
    }

    // Return only the public methods
    return {
        createAccount,
        login,
        deposit,
        withdraw,
        transfer,
        getHistory,
        getAccountDetails
    };

})();
