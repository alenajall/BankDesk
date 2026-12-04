package bankdesk.model;

/** Savings account: earns interest, but must always keep a minimum balance. */
public class SavingsAccount extends Account {

    public static final double MINIMUM_BALANCE = 100.0;
    public static final double ANNUAL_INTEREST_RATE = 0.04;   // 4% a year

    public SavingsAccount(int id, String accountNumber, int customerId, double balance, String status, String openedDate) {
        super(id, accountNumber, customerId, balance, status, openedDate);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public double getMonthlyInterest() {
        return getBalance() * ANNUAL_INTEREST_RATE / 12;
    }

    @Override
    public boolean canWithdraw(double amount) {
        return getBalance() - amount >= MINIMUM_BALANCE;
    }

    @Override
    public String getWithdrawRule() {
        return "Insufficient balance: savings accounts must keep at least Le " + (int) MINIMUM_BALANCE + ".";
    }
}
