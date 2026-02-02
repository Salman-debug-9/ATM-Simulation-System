import java.util.Scanner;

public class ATM {
    private Bank bank;
    private Scanner scanner;
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    public ATM() {
        this.bank = new Bank(); // Init bank which seeds accounts
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("Welcome to the ATM Machine");
        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next();
                continue;
            }

            int choice = scanner.nextInt();

            if (choice == 1) {
                login();
            } else if (choice == 2) {
                System.out.println("Thank you for using the ATM. Goodbye.");
                break;
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void login() {
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.next();

        if (accountNumber.equals("admin")) {
            System.out.print("Enter Admin PIN: ");
            String pin = scanner.next();
            if (pin.equals("1234")) {
                showAdminMenu();
                return;
            } else {
                System.out.println("Invalid Admin PIN.");
                return;
            }
        }

        Account account = bank.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }

        int attempts = 0;
        while (attempts < MAX_LOGIN_ATTEMPTS) {
            System.out.print("Enter PIN: ");
            String pin = scanner.next();

            if (account.validatePin(pin)) {
                System.out.println("Login successful.");
                showMenu(account);
                return;
            } else {
                attempts++;
                System.out.println("Incorrect PIN. Attempts left: " + (MAX_LOGIN_ATTEMPTS - attempts));
            }
        }

        System.out.println("Account locked due to multiple failed attempts.");
    }

    private void showMenu(Account account) {
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Balance Inquiry");
            System.out.println("2. Cash Withdrawal");
            System.out.println("3. Cash Deposit");
            System.out.println("4. Mini Statement");
            System.out.println("5. Undo Last Transaction");
            System.out.println("6. Currency Exchange");
            System.out.println("7. Generate Virtual Card");
            System.out.println("8. Change PIN");
            System.out.println("9. Transfer Fund");
            System.out.println("10. Loan Request");
            System.out.println("11. Loan Return");
            System.out.println("12. Logout");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next(); // Consume invalid input
                continue;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    account.showBalance();
                    break;
                case 2:
                    System.out.print("Enter amount to withdraw: ");
                    if (scanner.hasNextDouble()) {
                        account.withdraw(scanner.nextDouble());
                    } else {
                        System.out.println("Invalid amount.");
                        scanner.next();
                    }
                    break;
                case 3:
                    System.out.print("Enter amount to deposit: ");
                    if (scanner.hasNextDouble()) {
                        account.deposit(scanner.nextDouble());
                    } else {
                        System.out.println("Invalid amount.");
                        scanner.next();
                    }
                    break;
                case 4:
                    account.showMiniStatement();
                    break;
                case 5:
                    account.undoLastTransaction(this.bank); // Pass bank for transfer undo
                    break;
                case 6:
                    handleCurrencyExchange(account);
                    break;
                case 7:
                    System.out.println("Virtual Card: " + account.generateVirtualCard());
                    break;
                case 8:
                    System.out.print("Enter new PIN: ");
                    String newPin = scanner.next();
                    account.changePin(newPin);
                    break;
                case 9:
                    performTransfer(account);
                    break;
                case 10:
                    System.out.print("Enter loan amount (max 3x balance): ");
                    if (scanner.hasNextDouble()) {
                        account.requestLoan(scanner.nextDouble());
                    } else {
                        System.out.println("Invalid amount.");
                        scanner.next();
                    }
                    break;
                case 11:
                    System.out.print("Enter repayment amount: ");
                    if (scanner.hasNextDouble()) {
                        account.returnLoan(scanner.nextDouble());
                    } else {
                        System.out.println("Invalid amount.");
                        scanner.next();
                    }
                    break;
                case 12:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void handleCurrencyExchange(Account account) {
        int currencyChoice;
        do {
            System.out.println("Select currency to exchange:");
            System.out.println("1 - Dollar (USD)");
            System.out.println("2 - Euro (EUR)");
            System.out.print("Enter your choice: ");
            while (!scanner.hasNextInt()) {
                System.out.print("Invalid input. Enter 1 for Dollar or 2 for Euro: ");
                scanner.next();
            }
            currencyChoice = scanner.nextInt();
        } while (currencyChoice != 1 && currencyChoice != 2);

        System.out.print("Enter amount of foreign currency you want to buy: ");
        while (!scanner.hasNextDouble()) {
            System.out.print("Invalid input. Enter a valid amount: ");
            scanner.next();
        }
        double amount = scanner.nextDouble();

        account.currencyExchange(amount, currencyChoice);
    }

    private void performTransfer(Account sender) {
        System.out.print("Enter receiver's account number: ");
        String receiverAccNum = scanner.next();

        Account receiver = bank.findAccount(receiverAccNum); // Use bank to find

        if (receiver == null) {
            System.out.println("Receiver account not found.");
            return;
        }

        // The sender.sameBankTransfer check handles "same account" check too,
        // but checking here saves a method call if obvious.
        if (receiver.getAccountNumber().equals(sender.getAccountNumber())) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }

        System.out.print("Enter amount to transfer: ");
        if (!scanner.hasNextDouble()) {
            System.out.println("Invalid amount.");
            scanner.next();
            return;
        }
        double amount = scanner.nextDouble();

        sender.sameBankTransfer(receiver, amount);
    }

    private void showAdminMenu() {
        while (true) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Create New Account");
            System.out.println("2. Delete Account");
            System.out.println("3. View All Accounts");
            System.out.println("4. View Total Bank Holdings");
            System.out.println("5. Logout");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextInt()) {
                scanner.next();
                continue;
            }
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter New Account Number: ");
                    String accNum = scanner.next();
                    if (bank.findAccount(accNum) != null) {
                        System.out.println("Account already exists!");
                        break;
                    }
                    System.out.print("Enter PIN: ");
                    String pin = scanner.next();
                    System.out.print("Enter Initial Balance: ");
                    double bal = scanner.nextDouble();
                    System.out.print("Enter Type (Savings/Checking): ");
                    String type = scanner.next();
                    bank.addAccount(new Account(accNum, pin, bal, type));
                    System.out.println("Account created successfully.");
                    break;
                case 2:
                    System.out.print("Enter Account Number to Delete: ");
                    String delAcc = scanner.next();
                    if (bank.findAccount(delAcc) != null) {
                        bank.removeAccount(delAcc);
                        System.out.println("Account deleted.");
                    } else {
                        System.out.println("Account not found.");
                    }
                    break;
                case 3:
                    System.out.println("\nList of all Accounts:");
                    for (Account acc : bank.getAllAccounts()) {
                        System.out.println("Acc: " + acc.getAccountNumber() + " | Bal: " + acc.getBalance());
                    }
                    break;
                case 4:
                    System.out.println("Total Deposits in Bank: " + bank.getTotalBankBalance());
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}
