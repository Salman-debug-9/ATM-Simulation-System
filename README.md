# ATM Simulation

A Java-based console application simulating an Automated Teller Machine (ATM) system. This project demonstrates object-oriented programming principles, data structures (HashMap, LinkedList, Stack), and basic banking operations including an admin interface for system management.

## Features

### User Features
*   **Login**: Secure access with Account Number and PIN.
*   **Balance Inquiry**: Check current account balance.
*   **Cash Withdrawal**: Withdraw funds (subject to daily limits).
*   **Cash Deposit**: Deposit funds into the account.
*   **Fund Transfer**: Transfer money to other accounts within the same bank.
*   **Mini Statement**: View the last 5 transactions.
*   **Undo Transaction**: Reverse the last operation (Deposit, Withdrawal, Transfer).
*   **Currency Exchange**: Convert and withdraw funds in foreign currencies (USD, EUR).
*   **Loan System**: Request and repay loans (Max 3x current balance).
*   **Virtual Card**: Generate a virtual card number.
*   **Change PIN**: Update security credentials.

### Admin Features
*   **Dynamic Account Management**: Create and delete user accounts at runtime.
*   **System Overview**: View all active accounts and their balances.
*   **Bank Holdings**: View the total amount of money deposited in the bank.

## Project Structure

*   `ATMSimulation.java`: The main entry point of the application.
*   `ATM.java`: Handles the user interface, menu systems, and input validation.
*   `Bank.java`: manages the database of accounts using a `HashMap` for O(1) access and handles bank-wide statistics.
*   `Account.java`: Represents a user account, managing individual state (Balance, PIN, Loans) and history.
*   `Transaction.java`: A model class representing individual financial transactions.

## Data Structures Used

*   **HashMap**: Used in `Bank` to store accounts for efficient retrieval by account number.
*   **LinkedList**: Used in `Account` to store the history of transactions.
*   **Stack**: Used in `Account` to implement the "Undo Last Transaction" feature.

## Getting Started

### Prerequisites

*   Java Development Kit (JDK) installed.

### How to Run

1.  Compile the project:
    ```bash
    javac ATMSimulation.java
    ```

2.  Run the application:
    ```bash
    java ATMSimulation
    ```

### Default Credentials

**Admin Access:**
*   **Account Number**: `admin`
*   **PIN**: `1234`

**Sample User Accounts:**
*   Account: `12345` | PIN: `1234` | Balance: 5000 | Type: Savings
*   Account: `67890` | PIN: `5678` | Balance: 3000 | Type: Checking
*   Account: `11223` | PIN: `0000` | Balance: 2000 | Type: Savings
*   Account: `33445` | PIN: `4321` | Balance: 1500 | Type: Checking
*   Account: `55667` | PIN: `9999` | Balance: 10000| Type: Savings

## Usage

1.  **Launch the app.**
2.  **Login** as a user to perform banking operations.
3.  **Login** as `admin` to manage the system (add/remove users).
4.  **Exit** to close the simulation.
