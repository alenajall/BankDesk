package bankdesk.model;

/**
 * Current account: an everyday account that earns no interest.
 * It keeps Account's default withdrawal rule (no overdraft: the balance can go down to Le 0, never below),
 * while SavingsAccount overrides that rule with its own minimum balance.
 */
public class CurrentAccount extends Account {

    public CurrentAccount(int id, String accountNumber, int customerId, double balance, String status, String openedDate) {
        super(id, accountNumber, customerId, balance, status, openedDate);
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    @Override
    public double getMonthlyInterest() {
        return 0;
    }
}
