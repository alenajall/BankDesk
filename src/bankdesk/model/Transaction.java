package bankdesk.model;

import java.io.Serializable;

/** One money movement on an account. Transactions are never edited, only added. */
public class Transaction implements Serializable {

    public static final String DEPOSIT = "Deposit";
    public static final String WITHDRAWAL = "Withdrawal";
    public static final String TRANSFER_IN = "Transfer In";
    public static final String TRANSFER_OUT = "Transfer Out";

    private int id;
    private final int accountId;
    private final String accountNumber;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final String timestamp;   // yyyy-MM-dd HH:mm

    public Transaction(int id, int accountId, String accountNumber, String type, double amount,
                       double balanceAfter, String description, String timestamp) {
        this.id = id;
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = timestamp;
    }

    /** Money coming in shows as positive, money going out as negative. */
    public boolean isCredit() {
        return DEPOSIT.equals(type) || TRANSFER_IN.equals(type);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAccountId() { return accountId; }
    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }
    public String getTimestamp() { return timestamp; }
}
