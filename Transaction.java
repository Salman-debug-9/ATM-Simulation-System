public class Transaction {
    private String type;
    private double amount;
    private String details;
    // We can add a timestamp if needed, but keeping it simple for now

    public Transaction(String type, double amount, String details) {
        this.type = type;
        this.amount = amount;
        this.details = details;
    }

    public Transaction(String type, double amount) {
        this(type, amount, "");
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDetails() {
        return details;
    }

    @Override
    public String toString() {
        if (details.isEmpty()) {
            return type + ": " + amount;
        }
        return type + ": " + amount + " (" + details + ")";
    }
}
