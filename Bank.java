import java.util.HashMap;
import java.util.Map;

public class Bank {
    private Map<String, Account> accounts;

    public Bank() {
        accounts = new HashMap<>();
        seedAccounts();
    }

    private void seedAccounts() {
        addAccount(new Account("12345", "1234", 5000.0, "Savings"));
        addAccount(new Account("67890", "5678", 3000.0, "Checking"));
        addAccount(new Account("11223", "0000", 2000.0, "Savings"));
        addAccount(new Account("33445", "4321", 1500.0, "Checking"));
        addAccount(new Account("55667", "9999", 10000.0, "Savings"));
    }

    public void addAccount(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    public Account findAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    public boolean authenticateUser(String accountNumber, String pin) {
        Account account = findAccount(accountNumber);
        if (account != null) {
            return account.validatePin(pin);
        }
        return false;
    }

    public void removeAccount(String accountNumber) {
        accounts.remove(accountNumber);
    }

    public java.util.Collection<Account> getAllAccounts() {
        return accounts.values();
    }

    public double getTotalBankBalance() {
        double total = 0;
        for (Account acc : accounts.values()) {
            total += acc.getBalance(); // Assumes getBalance() exists in Account, checking next.
        }
        return total;
    }
}
