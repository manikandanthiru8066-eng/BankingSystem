# SimpleBank — Java Full Stack Banking System
### Spring Boot + MySQL + HTML/CSS/JS

> Built as a full-stack upgrade of a Java console banking app.  
> Demonstrates the complete Java backend stack — suitable for a **Cognizant Java Fullstack Internship** application.

---

## Tech Stack

| Layer      | Technology                        |
|------------|-----------------------------------|
| Backend    | Java 17, Spring Boot 3.2          |
| ORM        | Spring Data JPA / Hibernate       |
| Database   | MySQL 8.x                         |
| Security   | Spring Security + BCrypt           |
| API Style  | REST (JSON)                       |
| Frontend   | HTML5, CSS3, Vanilla JavaScript   |
| HTTP Client| Fetch API (browser-native)        |

---

## Project Structure

```
BankingFullStack/
├── backend/
│   ├── pom.xml                         ← Maven dependencies
│   ├── database_setup.sql              ← Run this in MySQL first
│   └── src/main/
│       ├── java/com/simplebank/
│       │   ├── BankingSystemApplication.java   ← Entry point
│       │   ├── model/
│       │   │   ├── Account.java                ← @Entity (accounts table)
│       │   │   └── Transaction.java            ← @Entity (transactions table)
│       │   ├── repository/
│       │   │   ├── AccountRepository.java      ← JPA CRUD for Account
│       │   │   └── TransactionRepository.java  ← JPA CRUD for Transaction
│       │   ├── service/
│       │   │   └── BankService.java            ← All business logic
│       │   ├── controller/
│       │   │   └── AccountController.java      ← REST API endpoints
│       │   └── config/
│       │       └── SecurityConfig.java         ← BCrypt + CORS setup
│       └── resources/
│           └── application.properties          ← MySQL config
│
└── frontend/
    ├── index.html      ← Home + Login page
    ├── register.html   ← Create account
    ├── dashboard.html  ← Account dashboard (deposit/withdraw/transfer/history)
    ├── api.js          ← All fetch() calls to Spring Boot APIs
    └── style.css       ← Complete dark-theme stylesheet
```

---

## Setup Instructions

### Step 1 — MySQL Setup
1. Open MySQL Workbench or the MySQL CLI
2. Run the SQL script:
   ```sql
   source /path/to/BankingFullStack/backend/database_setup.sql
   ```
3. This creates the `banking_db` database and all tables

### Step 2 — Configure Database Password
Open `backend/src/main/resources/application.properties`
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD   ← Change this
```

### Step 3 — Run the Spring Boot Backend
Open the `backend/` folder in IntelliJ IDEA or Eclipse.

**IntelliJ IDEA:**
- File → Open → select the `backend` folder
- Wait for Maven to download dependencies
- Run `BankingSystemApplication.java`
- Server starts at http://localhost:8080

**Eclipse:**
- File → Import → Maven → Existing Maven Projects
- Select the `backend` folder
- Run as → Spring Boot App

### Step 4 — Open the Frontend
The frontend is plain HTML — no build step needed.
- Open `frontend/index.html` in any browser
- OR use VS Code with Live Server extension for best experience

---

## REST API Endpoints

| Method | Endpoint                          | Description               |
|--------|-----------------------------------|---------------------------|
| POST   | `/api/bank/create`                | Create new account        |
| POST   | `/api/bank/login`                 | Login / authenticate      |
| POST   | `/api/bank/deposit`               | Deposit money             |
| POST   | `/api/bank/withdraw`              | Withdraw money            |
| POST   | `/api/bank/transfer`              | Transfer between accounts |
| GET    | `/api/bank/history/{accNum}`      | Transaction history       |
| GET    | `/api/bank/account/{accNum}`      | Account details           |
| GET    | `/api/bank/accounts`              | All accounts (admin)      |

---

## Key Java/Spring Concepts Demonstrated

- **@Entity / @Table** — JPA entity mapping to MySQL tables
- **@OneToMany / @ManyToOne** — relational mapping between Account and Transaction
- **@Repository** — Spring Data JPA with auto-generated queries from method names
- **@Service + @Transactional** — service layer with atomic DB transactions
- **@RestController + @RequestMapping** — REST API with JSON responses
- **BCryptPasswordEncoder** — secure password hashing
- **ResponseEntity** — typed HTTP responses with status codes
- **@CrossOrigin** — CORS configuration for frontend-backend communication
- **application.properties** — externalized configuration

---

## How It Maps to Your Original Console App

| Console (original)          | Full Stack (this project)                     |
|-----------------------------|-----------------------------------------------|
| `BankService.java`          | `BankService.java` (same logic, uses JPA)     |
| `Account.java`              | `Account.java` (now a JPA @Entity)            |
| `Transaction.java`          | `Transaction.java` (now a JPA @Entity)        |
| `FileHandler.java`          | Replaced by `AccountRepository.java` (MySQL)  |
| `Main.java` (Scanner menus) | `AccountController.java` (REST APIs) + HTML frontend |
| `accounts.txt`              | MySQL `banking_db` database                   |

---

*Simple Banking System — Cognizant Java Fullstack Internship Demo*
