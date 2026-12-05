package bankdesk.model;

import java.io.Serializable;

/** A bank employee who can sign in to BankDesk. The password itself is never stored, only its hash. */
public class Staff implements Serializable {

    // The three roles. Each one may do different things (see the can... methods below).
    public static final String MANAGER = "Branch Manager";
    public static final String TELLER = "Teller";
    public static final String LOAN_OFFICER = "Loan Officer";

    private int id;
    private final String username;
    private final String fullName;
    private final String role;
    private final String passwordHash;   // "salt:hash", see PasswordHasher

    public Staff(int id, String username, String fullName, String role, String passwordHash) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.passwordHash = passwordHash;
    }

    public String getFirstName() {
        return fullName.split(" ")[0];
    }

    /** Deposits, withdrawals, transfers, opening and freezing accounts: Tellers and the Manager. */
    public boolean canHandleCash() {
        return role.equals(MANAGER) || role.equals(TELLER);
    }

    /** Loan applications, approvals and rejections: Loan Officers and the Manager. */
    public boolean canHandleLoans() {
        return role.equals(MANAGER) || role.equals(LOAN_OFFICER);
    }

    /** Deleting a customer cannot be undone, so only the Manager may do it. */
    public boolean canDeleteCustomers() {
        return role.equals(MANAGER);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getPasswordHash() { return passwordHash; }
}
