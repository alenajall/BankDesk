package bankdesk.model;

import java.io.Serializable;

/**
 * Base class for every bank account (INHERITANCE).
 * SavingsAccount and CurrentAccount extend it and OVERRIDE the methods
 * that differ between account types (POLYMORPHISM): the bank code just calls
 * account.canWithdraw(...) and the right rule runs automatically.
 */
public abstract class Account implements Serializable {

    public static final String ACTIVE = "Active";
    public static final String FROZEN = "Frozen";

    private int id;
    private final String accountNumber;
    private final int customerId;
    private double balance;
    private String status;
    private final String openedDate;   // yyyy-MM-dd

    protected Account(int id, String accountNumber, int customerId, double balance, String status, String openedDate) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.status = status;
        this.openedDate = openedDate;
    }

    /** "Savings" or "Current". */
    public abstract String getAccountType();

    /** Interest the bank pays this account each month. */
    public abstract double getMonthlyInterest();

    /** Default rule: you can only withdraw money you have (no overdraft). Subclasses may override this. */
    public boolean canWithdraw(double amount) {
        return amount <= balance;
    }

    /** Explains the withdrawal rule to the user when canWithdraw() says no. */
    public String getWithdrawRule() {
        return "Insufficient balance.";
    }

    /**
     * Builds the right subclass from the type name stored in the database.
     * This is the only place that needs to know which subclasses exist.
     */
    public static Account create(String type, int id, String accountNumber, int customerId,
                                 double balance, String status, String openedDate) {
        if ("Current".equals(type)) {
            return new CurrentAccount(id, accountNumber, customerId, balance, status, openedDate);
        }
        return new SavingsAccount(id, accountNumber, customerId, balance, status, openedDate);
    }

    @Override
    public String toString() {
        return accountNumber + "  (" + getAccountType() + ")";
    }

    public boolean isActive() { return ACTIVE.equals(status); }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getAccountNumber() { return accountNumber; }
    public int getCustomerId() { return customerId; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getOpenedDate() { return openedDate; }
}
