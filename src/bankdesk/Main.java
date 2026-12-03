package bankdesk;

import bankdesk.db.DataStore;
import bankdesk.db.DataStoreException;
import bankdesk.db.DataStoreFactory;
import bankdesk.service.BankService;
import bankdesk.ui.LoginFrame;
import bankdesk.ui.Theme;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import java.util.Map;

/** Starts BankDesk: sets the look and feel, connects to storage, then opens the main window. */
public class Main {

    public static void main(String[] args) {
        setUpLookAndFeel();

        // Connect to storage before showing the window (MySQL, or the offline file if MySQL is unavailable).
        DataStore store = DataStoreFactory.create();
        BankService bank = new BankService(store);
        try {
            bank.addSampleDataIfEmpty();
        } catch (DataStoreException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Storage error", JOptionPane.ERROR_MESSAGE);
        }

        // All Swing work must happen on the Event Dispatch Thread. Staff sign in first.
        SwingUtilities.invokeLater(() -> new LoginFrame(bank).setVisible(true));
    }

    /** FlatLaf gives every standard Swing component a modern flat look. We use its dark theme, in BankDesk's colors. */
    public static void setUpLookAndFeel() {
        // FlatLaf builds all its colors from a few base values, so standard fields, lists and dialogs match the theme.
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@background", hex(Theme.SURFACE),
                "@foreground", hex(Theme.TEXT),
                "@accentColor", hex(Theme.PRIMARY),
                "@selectionBackground", hex(Theme.PRIMARY_SOFT),
                "@selectionForeground", hex(Theme.TEXT)));
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", Theme.font(Font.PLAIN, 13));
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusColor", Theme.withAlpha(Theme.PRIMARY, 110));
        UIManager.put("Component.focusedBorderColor", Theme.PRIMARY);
        UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ProgressBar.arc", 999);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);   // text over the filled part
        UIManager.put("ProgressBar.selectionBackground", Theme.TEXT);           // text over the empty part
        UIManager.put("ProgressBar.background", Theme.BORDER);
        UIManager.put("Table.selectionBackground", Theme.PRIMARY_SOFT);
        UIManager.put("OptionPane.messageFont", Theme.font(Font.PLAIN, 14));
        UIManager.put("TextComponent.background", Theme.BACKGROUND);   // input boxes sit darker than the cards
        UIManager.put("TextField.background", Theme.BACKGROUND);
        UIManager.put("PasswordField.background", Theme.BACKGROUND);
        UIManager.put("TextArea.background", Theme.BACKGROUND);
        UIManager.put("ComboBox.background", Theme.BACKGROUND);
        UIManager.put("Component.borderColor", Theme.BORDER);
    }

    /** A color as "#rrggbb", the format FlatLaf's settings use. */
    private static String hex(Color color) {
        return String.format("#%06x", color.getRGB() & 0xFFFFFF);
    }
}
