package bankdesk.model;

import java.io.Serializable;

/** A customer's request to borrow money. Staff approve or reject it. */
public class LoanApplication implements Serializable {

    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";

    public static final double ANNUAL_INTEREST_RATE = 0.18;   // 18% a year

    private int id;
    private final int customerId;
    private final double amount;
    private final int termMonths;
    private final double monthlyIncome;
    private final String purpose;
    private String status;
    private final String appliedDate;   // yyyy-MM-dd

    public LoanApplication(int id, int customerId, double amount, int termMonths, double monthlyIncome,
                           String purpose, String status, String appliedDate) {
        this.id = id;
        this.customerId = customerId;
        this.amount = amount;
        this.termMonths = termMonths;
        this.monthlyIncome = monthlyIncome;
        this.purpose = purpose;
        this.status = status;
        this.appliedDate = appliedDate;
    }

    /** Standard loan repayment formula: P * r / (1 - (1 + r)^-n). */
    public static double monthlyRepayment(double amount, int termMonths) {
        double r = ANNUAL_INTEREST_RATE / 12;
        return amount * r / (1 - Math.pow(1 + r, -termMonths));
    }

    public double getMonthlyRepayment() {
        return monthlyRepayment(amount, termMonths);
    }

    /** Share of monthly income that would go to repayments (0.0 to 1.0+). */
    public double getAffordabilityRatio() {
        return getMonthlyRepayment() / monthlyIncome;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public double getAmount() { return amount; }
    public int getTermMonths() { return termMonths; }
    public double getMonthlyIncome() { return monthlyIncome; }
    public String getPurpose() { return purpose; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAppliedDate() { return appliedDate; }
}
