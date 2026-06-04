# ATM Project — Completion Checklist

## Core Features
- [x] Login (User ID + PIN)
- [x] Withdraw with balance validation
- [x] Deposit
- [x] Transfer between accounts
- [x] Balance inquiry
- [x] Transaction history
- [x] Logout / session end

## Advanced Features
- [x] Multiple demo accounts (1001, 1002, 1003)
- [x] JSON file persistence (`data/bank_data.json`)
- [x] Session timeout (5 minutes)
- [x] Account lock after 3 failed PIN attempts
- [x] Daily withdrawal limit ($10,000)
- [x] Transaction receipts with unique IDs
- [x] PIN masking (password field)
- [x] Currency formatting (USD)

## Architecture
- [x] `model` — User, Account, Transaction
- [x] `service` — AuthService, TransactionManager, ATMService
- [x] `storage` — DataStore (Gson/JSON)
- [x] `util` — Security, Session, Currency, Receipts
- [x] `ui` — Swing login, dashboard, dialogs

## Deliverables
- [x] Maven `pom.xml` (Java 21)
- [x] `README.md` with setup instructions
- [x] `mvnw.cmd` (Maven Wrapper)
- [x] `run.bat` for one-click launch
- [x] Sample users auto-created on first run

## Run Commands
```bash
mvnw.cmd clean package
mvnw.cmd exec:java
```
Or double-click `run.bat`.
