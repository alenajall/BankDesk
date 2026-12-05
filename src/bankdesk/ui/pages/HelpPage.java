package bankdesk.ui.pages;

import bankdesk.db.DataStoreFactory;
import bankdesk.service.BankService;
import bankdesk.ui.Icons;
import bankdesk.ui.Theme;
import bankdesk.ui.components.CardPanel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/** Explains keyboard shortcuts, accessibility features, open-source license and where data is stored. */
public class HelpPage extends BasePage {

    private final JLabel storageText = new JLabel();

    public HelpPage(BankService bank) {
        super(bank, "Help & accessibility", "How to use BankDesk with a keyboard or screen reader, and how the project is shared.");

        JPanel grid = clearPanel(new GridLayout(2, 2, 20, 20));
        grid.add(infoCard("Keyboard shortcuts", Icons.DASHBOARD, Theme.PRIMARY,
                "<b>Ctrl + 1 ... 5</b> &nbsp;open a page (Overview, Customers, Transactions, Loans, Help)<br>"
                + "<b>Tab / Shift + Tab</b> &nbsp;move between fields and buttons<br>"
                + "<b>Alt + underlined letter</b> &nbsp;jump straight to a form field<br>"
                + "<b>Enter / Space</b> &nbsp;press the focused button or tile<br>"
                + "<b>Enter</b> in the amount field &nbsp;submits the transaction<br>"
                + "<b>Up / Down, Enter</b> &nbsp;choose an account from the suggestions as you type<br>"
                + "<b>Double-click</b> a customer &nbsp;shows their profile summary<br>"
                + "<b>Double-click</b> a transaction &nbsp;shows its receipt again<br>"
                + "<b>Esc</b> &nbsp;closes a receipt"));
        grid.add(infoCard("Accessibility", Icons.HELP, Theme.VIOLET,
                "&bull; Every field has a label that screen readers announce (Swing Accessibility API).<br>"
                + "&bull; Visible focus rings show where the keyboard is.<br>"
                + "&bull; Text colors meet WCAG AA contrast.<br>"
                + "&bull; Status is shown with words as well as color (never color alone).<br>"
                + "&bull; Errors open a dialog that screen readers read aloud.<br>"
                + "&bull; Layout adapts when the window is resized."));
        grid.add(infoCard("Open source & Digital Public Good", Icons.USERS, Theme.SUCCESS,
                "&bull; Released under the <b>MIT License</b>: free to use, study, change and share.<br>"
                + "&bull; Built only with open standards: Java, Swing, JDBC and MySQL.<br>"
                + "&bull; Data stays on your own server; no tracking and no external services.<br>"
                + "&bull; Modular layers (UI / service / database) make it easy to add<br>"
                + "&nbsp;&nbsp;new account types, pages or another database."));
        grid.add(storageCard());
        // Grid at the top: the cards are as tall as their text instead of stretching to fill the page.
        JPanel holder = clearPanel(new BorderLayout());
        holder.add(grid, BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    private CardPanel infoCard(String title, char icon, Color color, String html) {
        CardPanel card = new CardPanel(new BorderLayout());
        card.add(iconTitle(title, icon, color), BorderLayout.NORTH);
        JLabel text = new JLabel("<html><div style='line-height:1.5'>" + html + "</div></html>");
        text.setFont(Theme.font(Font.PLAIN, 13));
        text.setForeground(Theme.TEXT);
        text.setVerticalAlignment(SwingConstants.TOP);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private CardPanel storageCard() {
        CardPanel card = new CardPanel(new BorderLayout());
        card.add(iconTitle("Data storage", Icons.WALLET, Theme.WARNING), BorderLayout.NORTH);
        storageText.setFont(Theme.font(Font.PLAIN, 13));
        storageText.setVerticalAlignment(SwingConstants.TOP);
        card.add(storageText, BorderLayout.CENTER);
        return card;
    }

    /** Section title with a small icon tile in front of it. */
    private JLabel iconTitle(String title, char icon, Color color) {
        JLabel label = sectionTitle(title);
        label.setIcon(Icons.chip(icon, 18, 34, color));
        label.setIconTextGap(12);
        return label;
    }

    @Override
    public void refreshData() {
        boolean online = !bank.getStoreName().startsWith("Offline");
        String reason = DataStoreFactory.getFallbackReason();
        storageText.setText("<html><div style='line-height:1.5'>"
                + "Currently using: <b>" + bank.getStoreName() + "</b><br><br>"
                + (online
                    ? "All records are saved in MySQL. Transfers use database transactions, so money is never half-moved."
                    : "Records are saved in a file on this computer." + (reason == null ? "" : "<br>Reason: " + reason)
                      + "<br><br>To use MySQL, start the server and check <b>config/db.properties</b>. "
                      + "See README.md for setup steps.")
                + "</div></html>");
    }
}
