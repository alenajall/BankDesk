package bankdesk.ui.pages;

import bankdesk.db.DataStoreException;
import bankdesk.service.BankService;
import bankdesk.service.ValidationException;
import bankdesk.ui.Theme;
import bankdesk.ui.components.Toast;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Parent class of every page (INHERITANCE).
 * It gives all pages the same header, the same fade-in animation and the same helper methods.
 * Each page OVERRIDES refreshData() to reload its own data (POLYMORPHISM):
 * MainFrame simply calls page.refreshData() without knowing which page it is.
 */
public abstract class BasePage extends JPanel {

    protected final BankService bank;
    private float opacity = 1f;
    private Timer fadeTimer;

    protected BasePage(BankService bank, String title, String subtitle) {
        super(new BorderLayout(0, 22));
        this.bank = bank;
        setBackground(Theme.BACKGROUND);
        setBorder(new EmptyBorder(28, 32, 20, 32));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 26));
        titleLabel.setForeground(Theme.TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 14));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        getAccessibleContext().setAccessibleName(title + " page");
    }

    /** Reloads the page's data from the BankService. Every page must implement this. */
    public abstract void refreshData();

    // ------------------------------------------------------------------ background loading

    private int loadNumber;   // counts loads, so only the newest result is shown

    /**
     * Runs slow work (database queries) on a background thread with a SwingWorker, then shows the
     * result on the Event Dispatch Thread. The window stays responsive even if the database is slow.
     * Swing components may only be touched on the Event Dispatch Thread, so 'work' must not change the
     * screen; 'show' does that in done(), which Swing always runs on the Event Dispatch Thread.
     */
    protected <T> void loadInBackground(Callable<T> work, Consumer<T> show) {
        int thisLoad = ++loadNumber;
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();   // background thread
            }

            @Override
            protected void done() {   // Event Dispatch Thread
                if (thisLoad != loadNumber) {
                    return;   // a newer load was started meanwhile; its result will be shown instead
                }
                try {
                    show.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(BasePage.this, "Could not load the latest data:\n" + e.getCause().getMessage(),
                            "Storage error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ animation

    /** Fades the page in when it is opened. */
    public void playEnterAnimation() {
        if (fadeTimer != null) {
            fadeTimer.stop();
        }
        opacity = 0f;
        fadeTimer = new Timer(15, e -> {
            opacity = Math.min(1f, opacity + 0.08f);
            repaint();
            if (opacity >= 1f) {
                fadeTimer.stop();
            }
        });
        fadeTimer.start();
    }

    /** Paints the page (and everything inside it) with the current transparency. */
    @Override
    public void paint(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver.derive(opacity));
        super.paint(g2);
        g2.dispose();
    }

    // ------------------------------------------------------------------ running user actions

    /** Something the user asked to do. Returns the success message, or null to show nothing. */
    protected interface UserAction {
        String run() throws ValidationException;
    }

    /**
     * Runs a user action with the same error handling everywhere:
     * - success: green toast + reload the page
     * - invalid input: friendly warning dialog (screen readers read dialogs aloud)
     * - database problem: error dialog, nothing is lost
     */
    protected boolean runAction(UserAction action) {
        try {
            String message = action.run();
            refreshData();
            if (message != null) {
                Toast.show(this, message, Theme.SUCCESS);
            }
            return true;
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Please check the details", JOptionPane.WARNING_MESSAGE);
        } catch (DataStoreException e) {
            String cause = e.getCause() == null ? "" : "\n\nDetails: " + e.getCause().getMessage();
            JOptionPane.showMessageDialog(this, e.getMessage() + cause, "Storage error", JOptionPane.ERROR_MESSAGE);
            refreshData();   // reload so the screen shows what is really saved
        }
        return false;
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ------------------------------------------------------------------ small UI helpers

    /** Runs the given code every time the text in a field changes (DocumentListener). */
    protected static void onTextChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { action.run(); }

            @Override
            public void removeUpdate(DocumentEvent e) { action.run(); }

            @Override
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    protected static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 16));
        label.setForeground(Theme.TEXT);
        label.setBorder(new EmptyBorder(0, 0, 12, 0));
        return label;
    }

    /**
     * Adds "label above field" to a GridBagLayout form.
     * setLabelFor + mnemonic: Alt+letter jumps to the field, and screen readers read the label.
     */
    protected static void addFormRow(JPanel form, int row, String labelText, char mnemonic, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.font(Font.BOLD, 12));
        label.setForeground(Theme.TEXT_MUTED);
        label.setLabelFor(field);
        if (mnemonic != 0) {
            label.setDisplayedMnemonic(mnemonic);
        }
        field.getAccessibleContext().setAccessibleName(labelText);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row * 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(row == 0 ? 0 : 8, 0, 4, 0);
        form.add(label, c);

        c.gridy = row * 2 + 1;
        c.insets = new Insets(0, 0, 0, 0);
        form.add(field, c);
    }

    /** Pushes form rows to the top by adding an empty stretchy row at the bottom. */
    protected static void addFormFiller(JPanel form, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row * 2;
        c.weighty = 1;
        form.add(new JLabel(), c);
    }

    protected static JPanel buttonRow(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            if (i > 0) {
                row.add(Box.createHorizontalStrut(8));
            }
            row.add(buttons[i]);
        }
        return row;
    }

    /** A scroll pane without the default grey border, for use inside cards. */
    protected static JScrollPane cleanScroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Theme.SURFACE);
        return scroll;
    }

    /** A transparent panel, so the card's white background shows through. */
    protected static JPanel clearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
}
