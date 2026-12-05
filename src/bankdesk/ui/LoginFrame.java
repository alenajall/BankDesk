package bankdesk.ui;

import bankdesk.db.DataStoreException;
import bankdesk.service.BankService;
import bankdesk.service.ValidationException;
import bankdesk.ui.components.RoundedButton;
import bankdesk.ui.components.StyledTextField;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * The sign-in window shown when BankDesk starts and after signing out.
 * Layout: BorderLayout with a navy brand panel on the WEST and the form (GridBagLayout) in the CENTER.
 */
public class LoginFrame extends JFrame {

    private final BankService bank;
    private final StyledTextField usernameField = new StyledTextField("Your staff username");
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel errorLabel = new JLabel(" ");
    private final RoundedButton signInButton = RoundedButton.primary("Sign in");

    public LoginFrame(BankService bank) {
        super("BankDesk - Sign in");
        this.bank = bank;
        setIconImages(AppImages.windowIcons());   // logo in the title bar and taskbar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);
        setContentPane(root);

        // ActionListener: clicking the button, or pressing Enter anywhere in the window (default button).
        signInButton.addActionListener(e -> signIn());
        getRootPane().setDefaultButton(signInButton);
    }

    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.SIDEBAR);
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel brand = new JLabel("BankDesk", AppImages.logo(48), JLabel.LEFT);
        brand.setIconTextGap(12);
        brand.setFont(Theme.font(Font.BOLD, 26));
        brand.setForeground(Color.WHITE);
        // A fixed width lets the HTML text wrap onto several lines instead of being cut off.
        JLabel tagline = new JLabel("<html><div style='width:210px'>Customer Service Portal<br><br>"
                + "Serve customers, move money and review loans from one desk.</div></html>");
        tagline.setFont(Theme.font(Font.PLAIN, 14));
        tagline.setForeground(Theme.SIDEBAR_TEXT);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(brand, c);
        c.insets = new Insets(20, 0, 22, 0);
        panel.add(tagline, c);
        c.insets = new Insets(10, 0, 0, 0);
        panel.add(feature(Icons.USERS, "Customer profiles and KYC"), c);
        panel.add(feature(Icons.EXCHANGE, "Deposits, withdrawals, transfers"), c);
        panel.add(feature(Icons.BANKNOTE, "Loan applications and approvals"), c);
        return panel;
    }

    /** One line of the feature list: a small icon tile and a short text. */
    private JLabel feature(char icon, String text) {
        JLabel label = new JLabel(text, Icons.chip(icon, 18, 34, Theme.PRIMARY), JLabel.LEFT);
        label.setIconTextGap(12);
        label.setFont(Theme.font(Font.PLAIN, 13));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JPanel buildFormPanel() {
        JLabel title = new JLabel("Sign in");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("Use your staff account to continue.");
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(Theme.TEXT_MUTED);

        passwordField.setFont(Theme.font(Font.PLAIN, 14));
        passwordField.putClientProperty("JTextField.placeholderText", "Your password");   // FlatLaf hint text
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);       // eye button to show it

        errorLabel.setFont(Theme.font(Font.BOLD, 13));
        errorLabel.setForeground(Theme.DANGER);

        JLabel storage = new JLabel("●  " + bank.getStoreName());
        storage.setFont(Theme.font(Font.PLAIN, 12));
        storage.setForeground(bank.getStoreName().startsWith("Offline") ? Theme.WARNING : Theme.SUCCESS);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(340, 400));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(title, c);
        c.insets = new Insets(4, 0, 24, 0);
        form.add(subtitle, c);
        addField(form, c, "Username", 'U', usernameField);
        addField(form, c, "Password", 'P', passwordField);
        c.insets = new Insets(10, 0, 0, 0);
        form.add(errorLabel, c);
        c.insets = new Insets(14, 0, 0, 0);
        signInButton.setPreferredSize(new Dimension(0, 44));
        form.add(signInButton, c);
        c.insets = new Insets(24, 0, 0, 0);
        form.add(storage, c);

        JPanel panel = new JPanel(new GridBagLayout());   // default constraints center the form
        panel.setBackground(Theme.SURFACE);
        panel.add(form);
        return panel;
    }

    /** Label above field. setLabelFor + mnemonic: Alt+letter jumps to the field and screen readers read the label. */
    private void addField(JPanel form, GridBagConstraints c, String labelText, char mnemonic, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.font(Font.BOLD, 12));
        label.setForeground(Theme.TEXT_MUTED);
        label.setLabelFor(field);
        label.setDisplayedMnemonic(mnemonic);
        field.getAccessibleContext().setAccessibleName(labelText);
        field.setPreferredSize(new Dimension(0, 42));
        c.insets = new Insets(10, 0, 4, 0);
        form.add(label, c);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(field, c);
    }

    /** Checks the details. Success opens the main window; failure shows the reason and clears the password. */
    private void signIn() {
        passwordField.putClientProperty("JComponent.outline", null);
        try {
            bank.login(usernameField.getText(), new String(passwordField.getPassword()));
            dispose();
            new MainFrame(bank).setVisible(true);
        } catch (ValidationException e) {
            showError(e.getMessage());
            passwordField.setText("");
            passwordField.putClientProperty("JComponent.outline", "error");
            passwordField.requestFocusInWindow();
        } catch (DataStoreException e) {
            showError("Cannot reach the database. Please try again.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.getAccessibleContext().setAccessibleName(message);   // screen readers can announce it
    }
}
