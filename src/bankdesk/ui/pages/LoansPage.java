package bankdesk.ui.pages;

import bankdesk.model.Customer;
import bankdesk.model.LoanApplication;
import bankdesk.service.BankService;
import bankdesk.service.ValidationException;
import bankdesk.ui.Theme;
import bankdesk.ui.components.CardPanel;
import bankdesk.ui.components.MoneyRenderer;
import bankdesk.ui.components.RoundedButton;
import bankdesk.ui.components.StatusBadgeRenderer;
import bankdesk.ui.components.StyledTable;
import bankdesk.ui.components.StyledTextField;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.RowFilter;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Capture loan applications with a live repayment calculator, and approve or reject them. */
public class LoansPage extends BasePage {

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final StyledTextField amountField = new StyledTextField("500 - 1,000,000");
    private final JSlider termSlider = new JSlider(3, 60, 12);
    private final JLabel termLabel = new JLabel();
    private final StyledTextField incomeField = new StyledTextField("Customer's monthly income");
    private final JTextArea purposeArea = new JTextArea(3, 20);
    private final JLabel repaymentLabel = new JLabel();
    private final JProgressBar affordabilityBar = new JProgressBar(0, 100);
    private final JLabel affordabilityLabel = new JLabel(" ");
    private final RoundedButton submitButton = RoundedButton.primary("Submit application");

    private final JRadioButton allRadio = new JRadioButton("All", true);
    private final JRadioButton pendingRadio = new JRadioButton("Pending");
    private final JRadioButton approvedRadio = new JRadioButton("Approved");
    private final JRadioButton rejectedRadio = new JRadioButton("Rejected");
    private final StyledTable loanTable = new StyledTable("ID", "Customer", "Amount", "Term", "Per month", "% income", "Status", "Applied");
    private final TableRowSorter<TableModel> sorter = new TableRowSorter<>(loanTable.getModel());
    private final RoundedButton approveButton = RoundedButton.success("Approve & pay out");
    private final RoundedButton rejectButton = RoundedButton.danger("Reject");

    private List<LoanApplication> loans = List.of();

    public LoansPage(BankService bank) {
        super(bank, "Loan applications", "Check what a loan will cost the customer before they apply, then review every request.");

        JPanel center = clearPanel(new BorderLayout(20, 0));
        center.add(buildApplicationForm(), BorderLayout.WEST);
        center.add(buildReviewCard(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        wireEvents();
        updateCalculator();
        updateButtonStates();
    }

    // ------------------------------------------------------------------ layout

    private JScrollPane buildApplicationForm() {
        customerCombo.setPreferredSize(new Dimension(0, 38));
        termSlider.setOpaque(false);
        termSlider.setMajorTickSpacing(12);
        termSlider.setMinorTickSpacing(3);
        termSlider.setPaintTicks(true);
        termLabel.setFont(Theme.font(Font.BOLD, 13));
        termLabel.setForeground(Theme.PRIMARY_DARK);
        JPanel termRow = clearPanel(new BorderLayout(10, 0));
        termRow.add(termSlider, BorderLayout.CENTER);
        termRow.add(termLabel, BorderLayout.EAST);

        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);
        purposeArea.setFont(Theme.font(Font.PLAIN, 14));
        JScrollPane purposeScroll = new JScrollPane(purposeArea);

        // Calculator box: repayment and how much of the income it uses.
        repaymentLabel.setFont(Theme.font(Font.BOLD, 20));
        repaymentLabel.setForeground(Theme.TEXT);
        // A thin meter with its message underneath (text drawn on the bar itself was hard to read).
        affordabilityBar.setPreferredSize(new Dimension(0, 8));
        affordabilityBar.getAccessibleContext().setAccessibleName("Share of monthly income used by repayments");
        affordabilityLabel.setFont(Theme.font(Font.BOLD, 12));
        JPanel affordability = clearPanel(new BorderLayout(0, 6));
        affordability.add(affordabilityBar, BorderLayout.NORTH);
        affordability.add(affordabilityLabel, BorderLayout.CENTER);
        JLabel calcTitle = new JLabel("ESTIMATED MONTHLY REPAYMENT (18% A YEAR)");
        calcTitle.setFont(Theme.font(Font.BOLD, 11));
        calcTitle.setForeground(Theme.TEXT_MUTED);
        CardPanel calculator = new CardPanel(new GridLayout(3, 1, 0, 6));
        calculator.setBackground(Theme.SURFACE_ALT);
        calculator.setBorder(new EmptyBorder(14, 18, 16, 18));
        calculator.add(calcTitle);
        calculator.add(repaymentLabel);
        calculator.add(affordability);

        JPanel form = clearPanel(new GridBagLayout());
        addFormRow(form, 0, "Customer", 'U', customerCombo);
        addFormRow(form, 1, "Loan amount (Le)", 'M', amountField);
        addFormRow(form, 2, "Repayment period", 'R', termRow);
        addFormRow(form, 3, "Monthly income (Le)", 'I', incomeField);
        addFormRow(form, 4, "Purpose of the loan", 'P', purposeScroll);
        addFormRow(form, 5, " ", '\0', calculator);
        addFormRow(form, 6, " ", '\0', submitButton);
        addFormFiller(form, 7);

        CardPanel card = new CardPanel(new BorderLayout());
        card.add(sectionTitle("New application"), BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(card);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(360, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private CardPanel buildReviewCard() {
        loanTable.setRowSorter(sorter);
        loanTable.getColumnModel().getColumn(2).setCellRenderer(new MoneyRenderer(false));
        loanTable.getColumnModel().getColumn(4).setCellRenderer(new MoneyRenderer(false));
        loanTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        loanTable.setColumnWidths(40, 120, 112, 45, 98, 64, 90, 100);
        loanTable.getAccessibleContext().setAccessibleName("Loan applications");

        ButtonGroup filterGroup = new ButtonGroup();
        JPanel filters = clearPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel showLabel = new JLabel("Show:  ");
        showLabel.setForeground(Theme.TEXT_MUTED);
        filters.add(showLabel);
        for (JRadioButton radio : new JRadioButton[] {allRadio, pendingRadio, approvedRadio, rejectedRadio}) {
            filterGroup.add(radio);
            radio.setOpaque(false);
            filters.add(radio);
            radio.addActionListener(e -> applyFilter());   // ActionListener on each filter option
        }

        JPanel header = clearPanel(new BorderLayout());
        JLabel title = sectionTitle("Applications");
        header.add(title, BorderLayout.WEST);
        header.add(filters, BorderLayout.EAST);

        CardPanel card = new CardPanel(new BorderLayout(0, 12));
        card.add(header, BorderLayout.NORTH);
        card.add(cleanScroll(loanTable), BorderLayout.CENTER);
        card.add(buttonRow(approveButton, rejectButton), BorderLayout.SOUTH);
        return card;
    }

    // ------------------------------------------------------------------ events

    private void wireEvents() {
        // ChangeListener: update the calculator while the slider moves.
        termSlider.addChangeListener(e -> updateCalculator());
        // DocumentListener: update the calculator while typing.
        onTextChange(amountField, this::updateCalculator);
        onTextChange(incomeField, this::updateCalculator);

        submitButton.addActionListener(e -> submitApplication());
        approveButton.addActionListener(e -> decide(true));
        rejectButton.addActionListener(e -> decide(false));
        loanTable.getSelectionModel().addListSelectionListener(e -> updateButtonStates());
    }

    /** Live calculator: recalculates the repayment and colors the bar green / amber / red. */
    private void updateCalculator() {
        int term = termSlider.getValue();
        termLabel.setText(term + " months");
        double amount = parseOrZero(amountField.getText());
        double income = parseOrZero(incomeField.getText());
        if (amount <= 0) {
            repaymentLabel.setText("Le 0.00 / month");
            showAffordability(0, Theme.TEXT_MUTED, "Enter an amount to see the cost");
            return;
        }
        double monthly = LoanApplication.monthlyRepayment(amount, term);
        repaymentLabel.setText(BankService.money(monthly) + " / month");
        if (income <= 0) {
            showAffordability(0, Theme.TEXT_MUTED, "Enter monthly income to check affordability");
            return;
        }
        int percent = (int) Math.round(monthly / income * 100);
        if (percent <= 35) {
            showAffordability(percent, Theme.SUCCESS, percent + "% of income  ·  affordable");
        } else if (percent <= 50) {
            showAffordability(percent, Theme.WARNING, percent + "% of income  ·  risky");
        } else {
            showAffordability(percent, Theme.DANGER, percent + "% of income  ·  too high");
        }
    }

    /** Fills the meter and colors it and its message the same way (green, amber or red). */
    private void showAffordability(int percent, Color color, String message) {
        affordabilityBar.setValue(Math.min(100, percent));
        affordabilityBar.setForeground(color);
        affordabilityLabel.setForeground(color);
        affordabilityLabel.setText(message);
        affordabilityBar.getAccessibleContext().setAccessibleDescription(message);   // screen readers read the verdict
    }

    private static double parseOrZero(String text) {
        try {
            return Double.parseDouble(text.replace(",", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void updateButtonStates() {
        LoanApplication loan = selectedLoan();
        boolean pending = loan != null && LoanApplication.PENDING.equals(loan.getStatus());
        approveButton.setEnabled(pending);
        rejectButton.setEnabled(pending);
    }

    private void applyFilter() {
        String status = null;
        if (pendingRadio.isSelected()) status = LoanApplication.PENDING;
        if (approvedRadio.isSelected()) status = LoanApplication.APPROVED;
        if (rejectedRadio.isSelected()) status = LoanApplication.REJECTED;
        sorter.setRowFilter(status == null ? null : RowFilter.regexFilter("^" + status + "$", 6));
    }

    // ------------------------------------------------------------------ actions

    private void submitApplication() {
        boolean done = runAction(() -> {
            double amount = BankService.parseAmount(amountField.getText());
            double income;
            try {
                income = BankService.parseAmount(incomeField.getText());
            } catch (ValidationException e) {
                throw new ValidationException("Monthly income: " + e.getMessage());
            }
            Customer customer = (Customer) customerCombo.getSelectedItem();
            bank.applyForLoan(customer, amount, termSlider.getValue(), income, purposeArea.getText());
            return "Loan application for " + customer.getFullName() + " submitted";
        });
        if (done) {
            amountField.setText("");
            incomeField.setText("");
            purposeArea.setText("");
            termSlider.setValue(12);
        }
    }

    private void decide(boolean approve) {
        LoanApplication loan = selectedLoan();
        String name = bank.getCustomerName(loan.getCustomerId());
        String question = approve
                ? "Approve " + BankService.money(loan.getAmount()) + " for " + name + "?\nThe money will be paid into their account."
                : "Reject the loan application from " + name + "?";
        if (!confirm(question)) {
            return;
        }
        runAction(() -> {
            bank.decideLoan(loan, approve);
            return "Loan #" + loan.getId() + (approve ? " approved and paid out" : " rejected");
        });
    }

    private LoanApplication selectedLoan() {
        int viewRow = loanTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int id = (Integer) loanTable.getValueAt(viewRow, 0);
        return loans.stream().filter(l -> l.getId() == id).findFirst().orElse(null);
    }

    // ------------------------------------------------------------------ data

    @Override
    public void refreshData() {
        Object previousCustomer = customerCombo.getSelectedItem();
        DefaultComboBoxModel<Customer> customers = new DefaultComboBoxModel<>();
        Map<Integer, String> names = new HashMap<>();
        for (Customer c : bank.getCustomers()) {
            customers.addElement(c);
            names.put(c.getId(), c.getFullName());
            if (previousCustomer instanceof Customer && ((Customer) previousCustomer).getId() == c.getId()) {
                customers.setSelectedItem(c);
            }
        }
        customerCombo.setModel(customers);

        loans = bank.getLoans();
        loanTable.getTableModel().setRowCount(0);
        for (LoanApplication loan : loans) {
            loanTable.getTableModel().addRow(new Object[] {
                loan.getId(), names.get(loan.getCustomerId()), loan.getAmount(), loan.getTermMonths(),
                loan.getMonthlyRepayment(), (int) Math.round(loan.getAffordabilityRatio() * 100),
                loan.getStatus(), loan.getAppliedDate()});
        }
        updateButtonStates();
    }
}
