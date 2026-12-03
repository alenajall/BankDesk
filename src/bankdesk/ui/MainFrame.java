package bankdesk.ui;

import bankdesk.db.DataStoreFactory;
import bankdesk.model.Staff;
import bankdesk.service.BankService;
import bankdesk.ui.components.SidebarButton;
import bankdesk.ui.pages.BasePage;
import bankdesk.ui.pages.CustomersPage;
import bankdesk.ui.pages.DashboardPage;
import bankdesk.ui.pages.HelpPage;
import bankdesk.ui.pages.LoansPage;
import bankdesk.ui.pages.TransactionsPage;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The main window.
 * Layout: BorderLayout with the sidebar on the WEST, the pages in the CENTER (CardLayout shows one page at a time)
 * and a status bar in the SOUTH.
 */
public class MainFrame extends JFrame {

    public static final String OVERVIEW = "overview";
    public static final String CUSTOMERS = "customers";
    public static final String TRANSACTIONS = "transactions";
    public static final String LOANS = "loans";
    public static final String HELP = "help";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(cardLayout);
    private final JPanel navPanel = new JPanel();
    private final Map<String, BasePage> pages = new LinkedHashMap<>();
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private final BankService bank;
    private Timer clock;

    public MainFrame(BankService bank) {
        super("BankDesk - Customer Service Portal");
        this.bank = bank;
        setIconImages(AppImages.windowIcons());   // logo in the title bar and taskbar
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 720));
        // Fit the usable screen area (without the taskbar), up to 1440 x 900.
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1440, screen.width - 40), Math.min(900, screen.height - 20));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        pageContainer.setBackground(Theme.BACKGROUND);
        root.add(pageContainer, BorderLayout.CENTER);
        root.add(buildStatusBar(bank), BorderLayout.SOUTH);
        setContentPane(root);

        addPage(OVERVIEW, "Overview", Icons.DASHBOARD, new DashboardPage(bank, this), 1);
        addPage(CUSTOMERS, "Customers", Icons.USERS, new CustomersPage(bank), 2);
        // Each role only sees the pages it may use.
        if (bank.canHandleCash()) {
            addPage(TRANSACTIONS, "Transactions", Icons.EXCHANGE, new TransactionsPage(bank), 3);
        }
        if (bank.canHandleLoans()) {
            addPage(LOANS, "Loans", Icons.BANKNOTE, new LoansPage(bank), 4);
        }
        addPage(HELP, "Help & accessibility", Icons.HELP, new HelpPage(bank), 5);

        // WindowListener: ask before closing so nobody quits by accident in the middle of serving a customer.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int answer = JOptionPane.showConfirmDialog(MainFrame.this, "Close BankDesk?", "Exit",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (answer == JOptionPane.YES_OPTION) {
                    dispose();
                    System.exit(0);
                }
            }
        });

        showPage(OVERVIEW);
    }

    /** Registers a page: adds it to the CardLayout, creates its sidebar button and its Ctrl+number shortcut. */
    private void addPage(String key, String label, char icon, BasePage page, int shortcutNumber) {
        pages.put(key, page);
        pageContainer.add(page, key);

        SidebarButton button = new SidebarButton(label, icon);
        button.setToolTipText(label + "  (Ctrl+" + shortcutNumber + ")");
        button.getAccessibleContext().setAccessibleName(label);
        button.addActionListener(e -> showPage(key));   // ActionListener
        navButtons.put(key, button);
        navPanel.add(button);
        navPanel.add(Box.createVerticalStrut(4));

        // Key binding: Ctrl+1, Ctrl+2, ... work from anywhere in the window.
        KeyStroke keyStroke = KeyStroke.getKeyStroke('0' + shortcutNumber, InputEvent.CTRL_DOWN_MASK);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, key);
        getRootPane().getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showPage(key);
            }
        });
    }

    /** Switches to a page, reloads its data and plays the fade-in animation. */
    public void showPage(String key) {
        BasePage page = pages.get(key);
        if (page == null) {
            return;   // this role does not have that page
        }
        page.refreshData();          // polymorphism: each page reloads its own data
        cardLayout.show(pageContainer, key);
        page.playEnterAnimation();
        for (Map.Entry<String, SidebarButton> entry : navButtons.entrySet()) {
            entry.getValue().setCurrentPage(entry.getKey().equals(key));
        }
    }

    // ------------------------------------------------------------------ sidebar

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JLabel brand = new JLabel("BankDesk", AppImages.logo(40), JLabel.LEFT);
        brand.setIconTextGap(12);
        brand.setFont(Theme.font(Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Customer Service Portal");
        tagline.setFont(Theme.font(Font.PLAIN, 12));
        tagline.setForeground(new Color(0x94A3B8));
        tagline.setBorder(new EmptyBorder(2, 52, 0, 0));
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(0, 6, 30, 0));
        brandPanel.add(brand, BorderLayout.NORTH);
        brandPanel.add(tagline, BorderLayout.CENTER);

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(Theme.font(Font.BOLD, 11));
        menuLabel.setForeground(new Color(0x94A3B8));
        menuLabel.setBorder(new EmptyBorder(0, 22, 10, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // BoxLayout stacks the navigation buttons vertically.
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        navPanel.add(menuLabel);

        // Profile block: initials avatar, name and role, then the sign-out button. A line separates it from the menu.
        Staff staff = bank.getCurrentStaff();
        String name = staff == null ? "Guest" : staff.getFullName();
        String role = staff == null ? "" : staff.getRole();
        JLabel profile = new JLabel("<html><b style='color:white'>" + name + "</b><br>" + role + "</html>",
                Icons.avatar(initials(name), 38), JLabel.LEFT);
        profile.setIconTextGap(12);
        profile.setFont(Theme.font(Font.PLAIN, 12));
        profile.setForeground(new Color(0x94A3B8));
        profile.setBorder(new EmptyBorder(16, 8, 12, 0));
        profile.getAccessibleContext().setAccessibleName("Signed in as " + name + ", " + role);
        SidebarButton signOutButton = new SidebarButton("Sign out", Icons.LOGOUT);
        signOutButton.setToolTipText("Sign out and return to the sign-in screen");
        signOutButton.addActionListener(e -> signOut());   // ActionListener
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, Theme.SIDEBAR_HOVER));
        footer.add(profile, BorderLayout.NORTH);
        footer.add(signOutButton, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    /** "Mariama Koroma" gives "MK". */
    private static String initials(String fullName) {
        String result = "";
        for (String part : fullName.trim().split(" +")) {
            if (!part.isEmpty() && result.length() < 2) {
                result += Character.toUpperCase(part.charAt(0));
            }
        }
        return result;
    }

    /** Asks first, then closes this window and shows the sign-in screen again. */
    private void signOut() {
        int answer = JOptionPane.showConfirmDialog(this, "Sign out of BankDesk?", "Sign out",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            bank.logout();
            clock.stop();
            dispose();
            new LoginFrame(bank).setVisible(true);
        }
    }

    // ------------------------------------------------------------------ status bar

    private JPanel buildStatusBar(BankService bank) {
        boolean online = !bank.getStoreName().startsWith("Offline");
        JLabel storeLabel = new JLabel("●  " + bank.getStoreName() + (online ? "  -  connected" : ""));
        storeLabel.setForeground(online ? Theme.SUCCESS : Theme.WARNING);
        storeLabel.setFont(Theme.font(Font.BOLD, 12));
        if (!online) {
            storeLabel.setToolTipText(DataStoreFactory.getFallbackReason());
        }

        JLabel clockLabel = new JLabel();
        clockLabel.setFont(Theme.font(Font.PLAIN, 12));
        clockLabel.setForeground(Theme.TEXT_MUTED);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("EEE d MMM yyyy  ·  HH:mm:ss");
        // A Swing Timer fires an ActionEvent every second to update the clock.
        clock = new Timer(1000, e -> clockLabel.setText("Ctrl + page number to switch pages     " + LocalDateTime.now().format(format)));
        clock.setInitialDelay(0);
        clock.start();

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.SURFACE);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(7, 18, 7, 18)));
        bar.add(storeLabel, BorderLayout.WEST);
        bar.add(clockLabel, BorderLayout.EAST);
        return bar;
    }
}
