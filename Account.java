import java.util.LinkedList;
import java.util.Stack;

public class Account {
    private String accountNumber;
    private String pin;
    private double balance;
    private LinkedList<Transaction> transactionHistory;
    private Stack<Transaction> undoStack;
    private String accountType;
    private double dailyWithdrawalLimit;
    private double withdrawnToday;
    private double loanBalance;

    public Account(String accountNumber, String pin, double balance, String accountType) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.transactionHistory = new LinkedList<>();
        this.undoStack = new Stack<>();
        this.accountType = accountType;
        this.dailyWithdrawalLimit = (accountType.equals("Savings")) ? 2000.0 : 5000.0;
        this.loanBalance = 0.0;
        this.withdrawnToday = 0.0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public boolean validatePin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }

    public void showBalance() {
        System.out.println("Current Balance: " + balance);
        recordTransaction("Balance Inquiry", balance);
    }

    public void changePin(String newPin) {
        this.pin = newPin;
        System.out.println("PIN changed successfully.");
    }

    public void withdraw(double amount) {
        if (amount > balance) {
            System.out.println("Insufficient funds.");
        } else if ((withdrawnToday + amount) > dailyWithdrawalLimit) {
            System.out.println("Daily withdrawal limit exceeded.");
        } else {
            balance -= amount;
            withdrawnToday += amount;
            System.out.println("Withdrawal successful. New Balance: " + balance);

            recordTransaction("Withdrawal", amount);
            // Push the *action to undo* onto the stack.
            // Undo of Withdraw X is Deposit X.
            undoStack.push(new Transaction("Deposit", amount, "Undo Withdrawal"));
        }
    }

    public void deposit(double amount) {
        balance += amount;
        System.out.println("Deposit successful. New Balance: " + balance);

        recordTransaction("Deposit", amount);
        // Undo of Deposit X is Withdraw X.
        undoStack.push(new Transaction("Withdrawal", amount, "Undo Deposit"));
    }

    public void undoLastTransaction(Bank bank) {
        if (!undoStack.isEmpty()) {
            Transaction undoAction = undoStack.pop();
            String type = undoAction.getType();
            double amount = undoAction.getAmount();

            if (type.equals("Deposit")) {
                // We are undoing a withdrawal, so we deposit money back
                balance += amount;
                System.out.println("Undo successful: Deposited back " + amount);
            } else if (type.equals("Withdrawal")) {
                // We are undoing a deposit, so we withdraw money
                balance -= amount;
                System.out.println("Undo successful: Withdrawn " + amount);
            } else if (type.equals("ReverseTransfer")) {
                // Undo a transfer
                // For a transfer, the undoAction details store the receiver's account number
                // Format of details for transfer undo: "Receiver:12345"
                String details = undoAction.getDetails();
                String receiverAccountNumber = details.split(":")[1];

                Account receiver = bank.findAccount(receiverAccountNumber);
                if (receiver != null && receiver.balance >= amount) {
                    receiver.balance -= amount;
                    this.balance += amount;
                    System.out.println(
                            "Undo successful: Reversed transfer of " + amount + " from " + receiverAccountNumber);
                } else {
                    System.out.println("Undo failed: Insufficient funds in receiver's account or account not found.");
                }
            }
        } else {
            System.out.println("No transactions to undo.");
        }
    }

    public void showMiniStatement() {
        System.out.println("Mini Statement (Last 5 Transactions):");
        int count = 0;
        int size = transactionHistory.size();
        for (int i = Math.max(0, size - 5); i < size; i++) {
            System.out.println(transactionHistory.get(i));
            count++;
        }
        if (count == 0) {
            System.out.println("No recent transactions.");
        }
    }

    public void currencyExchange(double foreignCurrencyAmount, int choice) {
        final double USD_RATE = 300.0;
        final double EUR_RATE = 350.0;

        double rate = (choice == 1) ? USD_RATE : EUR_RATE;
        String currencyName = (choice == 1) ? "USD" : "EUR";

        double costInLocalCurrency = foreignCurrencyAmount * rate;

        if (costInLocalCurrency > balance) {
            System.out.println("Insufficient funds for currency exchange.");
        } else {
            balance -= costInLocalCurrency;
            // Undo of this is a deposit
            undoStack.push(new Transaction("Deposit", costInLocalCurrency, "Undo Exchange"));

            System.out.println("Currency Exchange Successful.");
            System.out.println("Exchanged " + foreignCurrencyAmount + " " + currencyName + " for " + costInLocalCurrency
                    + " local currency.");
            recordTransaction("Currency Exchange (" + currencyName + ")", costInLocalCurrency);
        }
    }

    public String generateVirtualCard() {
        return "VIRTUAL-" + (int) (Math.random() * 1000000);
    }

    public boolean sameBankTransfer(Account receiver, double amount) {
        if (amount > balance) {
            System.out.println("Insufficient funds for transfer.");
            return false;
        }

        if (receiver == null) {
            System.out.println("Receiver account not found.");
            return false;
        }

        if (receiver.getAccountNumber().equals(this.accountNumber)) {
            System.out.println("Cannot transfer to the same account.");
            return false;
        }

        this.balance -= amount;
        receiver.balance += amount;

        // Undo of this transfer means I get money back, receiver loses money
        // We call this ReverseTransfer
        undoStack.push(new Transaction("ReverseTransfer", amount, "Receiver:" + receiver.getAccountNumber()));

        this.recordTransaction("Transfer Out", amount);
        receiver.recordTransaction("Transfer In", amount);

        System.out.println("Transfer Successful. Transferred " + amount + " to Account " + receiver.getAccountNumber());
        return true;
    }

    public void requestLoan(double amount) {
        if (loanBalance > 0) {
            System.out.println("Loan request denied. You already have an outstanding loan of: " + loanBalance);
            return;
        }

        double maxLoanAmount = balance * 3;
        if (amount <= 0) {
            System.out.println("Invalid loan amount.");
            return;
        }
        if (amount > maxLoanAmount) {
            System.out.println("Loan request denied. Maximum allowed loan is: " + maxLoanAmount);
            return;
        }

        balance += amount;
        loanBalance = amount;
        System.out.println("Loan approved. Amount credited: " + amount);
        System.out.println("New Balance: " + balance);
        System.out.println("Total Loan Balance: " + loanBalance);
        recordTransaction("Loan Received", amount);
        // Note: Loans usually complicated to undo instantly as a stack operation
        // without logic, leaving as is.
    }

    public void returnLoan(double amount) {
        if (loanBalance == 0) {
            System.out.println("You have no outstanding loans to repay.");
            return;
        }
        if (amount <= 0) {
            System.out.println("Invalid repayment amount.");
            return;
        }
        if (amount > balance) {
            System.out.println("Insufficient funds to repay the loan.");
            return;
        }

        if (amount >= loanBalance) {
            balance -= loanBalance;
            System.out.println("Loan fully repaid.");
            loanBalance = 0;
        } else {
            loanBalance -= amount;
            balance -= amount;
            System.out.println("Partial loan repayment successful. Remaining Loan Balance: " + loanBalance);
        }

        System.out.println("New Balance: " + balance);
        recordTransaction("Loan Repayment", amount);
    }

    private void recordTransaction(String type, double amount) {
        if (transactionHistory.size() >= 100) {
            transactionHistory.removeFirst();
        }
        transactionHistory.add(new Transaction(type, amount));
    }
}
