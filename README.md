# 🏦 ATM Banking System

A professional desktop banking application developed using **Java 21**, **Swing GUI**, **Maven**, and **JSON-based persistence**.

The project simulates a real-world ATM system with secure authentication, transaction processing, account management, session security, and transaction history tracking.

---

# 🚀 Project Overview

Traditional ATM simulations often focus only on basic deposit and withdrawal functionality.

This project extends those concepts by implementing production-style banking features including:

* Secure authentication
* Account locking mechanisms
* Session timeout protection
* Transaction history management
* Daily withdrawal limits
* Fund transfers
* Receipt generation
* Persistent data storage

The application follows a layered architecture to maintain separation of concerns and improve maintainability.

---

# ✨ Features

## Authentication & Security

* User ID + PIN Login
* SHA-256 Salted Password Hashing
* Account Lock after 3 Failed Attempts
* Automatic Unlock after 5 Minutes
* Session Timeout Protection
* Input Validation & Error Handling

## Banking Operations

* Balance Inquiry
* Cash Withdrawal
* Cash Deposit
* Money Transfer
* Transaction History
* Account Information

## Transaction Controls

* Daily Withdrawal Limit
* Maximum Transaction Amount
* Unique Transaction IDs
* Timestamp Tracking
* Balance Verification

## Data Persistence

* JSON File Storage
* Automatic Data Loading
* Automatic Data Saving
* Persistent User Accounts

## User Experience

* Modern Swing Interface
* Dashboard-Based Navigation
* Dialog-Based Transactions
* Transaction Receipts
* Error Notifications
* Success Confirmations

---

# 🛠 Technology Stack

## Backend

* Java 21
* Maven
* Gson

## Desktop UI

* Java Swing

## Data Storage

* JSON File Storage

## Security

* SHA-256 Password Hashing
* Session Management
* Account Lock Protection

---

# 🏗 Architecture

```text
┌─────────────┐
│ Presentation│
│  Swing GUI  │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Business    │
│ Services    │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ Persistence │
│ JSON Store  │
└─────────────┘
```

---

# 📂 Project Structure

```text
src/main/java/com/atm/

├── Main.java
├── ATM.java

├── model/
│   ├── User.java
│   ├── Account.java
│   └── Transaction.java

├── service/
│   ├── AuthService.java
│   ├── TransactionService.java
│   └── ATMService.java

├── storage/
│   └── JsonStorage.java

├── util/
│   ├── SecurityUtil.java
│   ├── CurrencyUtil.java
│   ├── SessionManager.java
│   └── ReceiptGenerator.java

└── ui/
    ├── LoginFrame.java
    ├── DashboardFrame.java
    └── Dialogs
```

---

# ⚙️ Installation & Setup

## Prerequisites

* Java JDK 21+
* Maven 3.6+

## Run Using Maven

```bash
mvn clean package
mvn exec:java
```

## Run Executable JAR

```bash
mvn clean package
java -jar target/atm-banking-system-1.0.0.jar
```

## Run Using IDE

1. Import as Maven Project
2. Wait for dependency download
3. Run:

```text
com.atm.Main
```

---

# 👤 Demo Accounts

| User ID | PIN  | Balance |
| ------- | ---- | ------- |
| 1001    | 1234 | $50,000 |
| 1002    | 4321 | $30,000 |
| 1003    | 5678 | $15,000 |

### Transfer Example

Sender:

```text
1001
```

Recipient:

```text
1002
```

Amount:

```text
500
```

Transfers support both:

* User ID
* Account Number

---

# 🔒 Security Features

| Feature                 | Description         |
| ----------------------- | ------------------- |
| PIN Hashing             | SHA-256 Salted Hash |
| Failed Login Protection | Account Lock        |
| Session Management      | Auto Logout         |
| Transaction Validation  | Amount Verification |
| Withdrawal Limits       | Daily Protection    |

---

# 📸 Screenshots

## Login Screen

login.png

## Dashboard

dashboard.png

## Deposit Transaction

deposit.png

## Withdrawal Transaction

withdraw.png

## Transfer Funds

transfer.png

## Transaction History

history.png

---

# 📈 Learning Outcomes

This project demonstrates:

* Object-Oriented Programming
* Layered Architecture
* Secure Authentication Design
* File-Based Persistence
* Desktop GUI Development
* Exception Handling
* Session Management
* Software Design Principles
* Financial Transaction Processing

---

# 💼 Resume Highlights

* Developed a desktop ATM banking application using Java 21 and Swing GUI.
* Implemented secure authentication using SHA-256 password hashing.
* Designed layered architecture separating UI, business logic, and persistence.
* Built transaction processing features including deposits, withdrawals, transfers, and transaction history.
* Implemented account locking and session timeout mechanisms for enhanced security.
* Created persistent JSON-based storage system without requiring a database.

---

# 🔮 Future Enhancements

* MySQL Database Integration
* Online Banking Module
* Multi-User Concurrent Access
* Admin Dashboard
* Email Notifications
* OTP-Based Authentication
* Account Statements (PDF)
* Cloud Deployment

---

# 📄 License

This project is intended for educational, portfolio, internship, and learning purposes.
