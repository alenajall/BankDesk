package bankdesk.ui.pages;

import bankdesk.model.Staff;
import bankdesk.model.Transaction;
import bankdesk.service.BankService;
import bankdesk.ui.Icons;
import bankdesk.ui.MainFrame;
import bankdesk.ui.Theme;
import bankdesk.ui.components.ActivityChart;
import bankdesk.ui.components.CardPanel;
import bankdesk.ui.components.StatCard;

import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.ListCellRenderer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/** The home page: a welcome, key numbers, a 7-day activity chart, the latest transactions and shortcut tiles. */
public class DashboardPage extends BasePage {

    private static final int CHART_DAYS = 7;

    private final StatCard customersCard = new StatCard("Customers", "Registered account holders", Icons.USERS, Theme.PRIMARY, false);
    private final StatCard accountsCard = new StatCard("Active accounts", "Not frozen, ready to use", Icons.CARD, Theme.VIOLET, false);
    private final StatCard depositsCard = new StatCard("Total deposits", "Across all accounts", Icons.WALLET, Theme.SUCCESS, true);
    private final StatCard loansCard = new StatCard("Pending loans", "Waiting for a decision", Icons.CLOCK, Theme.WARNING, false);
    private final ActivityChart activityChart = new ActivityChart();
    private final JLabel activitySummary = new JLabel(" ");
    private final JPanel statsGrid = clearPanel(new GridLayout(0, 4, 16, 16));
    private final JPanel body = clearPanel(new BorderLayout(0, 20));
    private final JScrollPane bodyScroll = new JScrollPane(body);
    private final DefaultListModel<Transaction> recentModel = new DefaultListModel<>();
    private final JList<Transaction> recentList = new JList<>();

    public DashboardPage(BankService bank, MainFrame frame) {
        super(bank, greeting(bank.getCurrentStaff()), "Today at a glance: customers, money held and work waiting for you.");

        statsGrid.add(customersCard);
        statsGrid.add(accountsCard);
        statsGrid.add(depositsCard);
        statsGrid.add(loansCard);

        // ComponentListener: responsive layout.
        // - 4 cards in a row on wide windows, 2 x 2 on narrow ones.
        // - The content fills the page, but never gets shorter than it needs: on short windows it scrolls instead.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int columns = getWidth() < 1050 ? 2 : 4;
                GridLayout grid = (GridLayout) statsGrid.getLayout();
                if (grid.getColumns() != columns) {
                    grid.setColumns(columns);
                }
                int neededHeight = columns == 4 ? 640 : 800;
                Dimension visible = bodyScroll.getViewport().getSize();
                body.setPreferredSize(new Dimension(visible.width, Math.max(visible.height, neededHeight)));
                body.revalidate();
            }
        });

        // Recent transactions card (JList with a custom renderer).
        recentList.setModel(recentModel);
        recentList.setCellRenderer(new TransactionRow());
        recentList.getAccessibleContext().setAccessibleName("Recent transactions");
        CardPanel recentCard = new CardPanel(new BorderLayout());
        recentCard.add(sectionTitle("Recent transactions"), BorderLayout.NORTH);
        recentCard.add(cleanScroll(recentList), BorderLayout.CENTER);

        // Quick action tiles: clickable cards that open other pages.
        CardPanel actionsCard = new CardPanel(new BorderLayout());
        actionsCard.add(sectionTitle("Quick actions"), BorderLayout.NORTH);
        // Only the shortcuts this staff member's role may use.
        JPanel tiles = clearPanel(new GridLayout(0, 1, 0, 12));   // 0 rows = as many as there are tiles
        tiles.add(actionTile("Register a customer", "Create a profile and look up accounts",
                Icons.USER_PLUS, Theme.PRIMARY, () -> frame.showPage(MainFrame.CUSTOMERS)));
        if (bank.canHandleCash()) {
            tiles.add(actionTile("Deposit, withdraw or transfer", "Serve a customer at the counter",
                    Icons.COINS, Theme.SUCCESS, () -> frame.showPage(MainFrame.TRANSACTIONS)));
        }
        if (bank.canHandleLoans()) {
            tiles.add(actionTile("Review loan applications", "Approve or reject pending requests",
                    Icons.LOAN_FILE, Theme.WARNING, () -> frame.showPage(MainFrame.LOANS)));
        }
        actionsCard.add(tiles, BorderLayout.CENTER);

        // Activity chart card: title on the left, totals on the right, bars below.
        activitySummary.setFont(Theme.font(Font.PLAIN, 13));
        activitySummary.setForeground(Theme.TEXT_MUTED);
        activitySummary.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel chartTitle = sectionTitle("Transaction activity, last " + CHART_DAYS + " days");
        chartTitle.setBorder(new EmptyBorder(0, 0, 2, 0));
        JPanel chartHeader = clearPanel(new BorderLayout());
        chartHeader.add(chartTitle, BorderLayout.NORTH);
        chartHeader.add(activitySummary, BorderLayout.CENTER);
        CardPanel chartCard = new CardPanel(new BorderLayout());
        chartCard.add(chartHeader, BorderLayout.NORTH);
        chartCard.add(activityChart, BorderLayout.CENTER);
        chartCard.setPreferredSize(new Dimension(0, 230));

        JPanel mainColumn = clearPanel(new BorderLayout(0, 20));
        mainColumn.add(chartCard, BorderLayout.NORTH);
        mainColumn.add(recentCard, BorderLayout.CENTER);

        JPanel lowerRow = clearPanel(new BorderLayout(20, 0));
        lowerRow.add(mainColumn, BorderLayout.CENTER);
        actionsCard.setPreferredSize(new Dimension(380, 0));
        lowerRow.add(actionsCard, BorderLayout.EAST);

        body.add(statsGrid, BorderLayout.NORTH);
        body.add(lowerRow, BorderLayout.CENTER);
        bodyScroll.setBorder(null);
        bodyScroll.setOpaque(false);
        bodyScroll.getViewport().setOpaque(false);
        bodyScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(bodyScroll, BorderLayout.CENTER);
    }

    /** "Good morning, Mariama" (morning, afternoon or evening, from the clock). */
    private static String greeting(Staff staff) {
        int hour = LocalTime.now().getHour();
        String partOfDay = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        return staff == null ? partOfDay : partOfDay + ", " + staff.getFirstName();
    }

    private CardPanel actionTile(String title, String description, char icon, Color color, Runnable onClick) {
        // GridBagLayout keeps the icon and the text block centered vertically in the tile.
        CardPanel tile = new CardPanel(new GridBagLayout());
        tile.setBackground(Theme.SURFACE_ALT);
        tile.setBorder(new EmptyBorder(14, 18, 16, 18));
        JLabel titleLabel = new JLabel(title + "  →");
        titleLabel.setFont(Theme.font(Font.BOLD, 14));
        titleLabel.setForeground(Theme.PRIMARY_DARK);
        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(Theme.font(Font.PLAIN, 12));
        descriptionLabel.setForeground(Theme.TEXT_MUTED);
        JPanel text = clearPanel(new GridLayout(2, 1, 0, 4));
        text.add(titleLabel);
        text.add(descriptionLabel);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 0, 14);
        tile.add(new JLabel(Icons.chip(icon, 22, 44, color)), c);
        c.insets = new Insets(0, 0, 0, 0);
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        tile.add(text, c);
        tile.makeClickable(title, onClick);
        return tile;
    }

    /** Every number the dashboard shows, gathered in one go on the background thread. */
    private record DashboardData(int customers, int activeAccounts, double deposits, int pendingLoans,
                                 int[] perDay, int totalTransactions, int today, List<Transaction> recent) {
    }

    @Override
    public void refreshData() {
        // The queries run in the background (SwingWorker), so the window never freezes while the database answers.
        loadInBackground(() -> new DashboardData(
                bank.countCustomers(), bank.countActiveAccounts(), bank.getTotalDeposits(), bank.countPendingLoans(),
                bank.countTransactionsPerDay(CHART_DAYS), bank.countTransactions(), bank.countTransactionsToday(),
                bank.getRecentTransactions(15)), this::showData);   // only the 15 newest rows are fetched
    }

    /** Puts the loaded numbers on the screen. Runs on the Event Dispatch Thread. */
    private void showData(DashboardData data) {
        customersCard.setValue(data.customers());
        accountsCard.setValue(data.activeAccounts());
        depositsCard.setValue(data.deposits());
        loansCard.setValue(data.pendingLoans());

        // Chart: one bar per day, labelled "Mon", "Tue", ... and "Today" for the last one.
        String[] dayNames = new String[CHART_DAYS];
        for (int i = 0; i < CHART_DAYS; i++) {
            LocalDate day = LocalDate.now().minusDays(CHART_DAYS - 1 - i);
            dayNames[i] = i == CHART_DAYS - 1 ? "Today" : day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        activityChart.setData(data.perDay(), dayNames);
        activitySummary.setText(String.format("%,d transactions in total  ·  %,d today",
                data.totalTransactions(), data.today()));

        recentModel.clear();
        for (Transaction t : data.recent()) {
            recentModel.addElement(t);
        }
        recentList.ensureIndexIsVisible(0);   // always start at the newest transaction
    }

    /** How one transaction looks inside the JList: direction icon, description and date, then the amount. */
    private static class TransactionRow extends JPanel implements ListCellRenderer<Transaction> {

        private static final Icon MONEY_IN = Icons.chip(Icons.MONEY_IN, 18, 36, Theme.SUCCESS);
        private static final Icon MONEY_OUT = Icons.chip(Icons.MONEY_OUT, 18, 36, Theme.DANGER);

        private final JLabel directionLabel = new JLabel();
        private final JLabel descriptionLabel = new JLabel();
        private final JLabel detailLabel = new JLabel();
        private final JLabel amountLabel = new JLabel();

        TransactionRow() {
            super(new BorderLayout(12, 2));
            setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(10, 14, 10, 14)));
            descriptionLabel.setFont(Theme.font(Font.BOLD, 13));
            descriptionLabel.setForeground(Theme.TEXT);
            detailLabel.setFont(Theme.font(Font.PLAIN, 12));
            detailLabel.setForeground(Theme.TEXT_MUTED);
            amountLabel.setFont(Theme.font(Font.BOLD, 14));
            JPanel left = new JPanel(new GridLayout(2, 1));
            left.setOpaque(false);
            left.add(descriptionLabel);
            left.add(detailLabel);
            add(directionLabel, BorderLayout.WEST);
            add(left, BorderLayout.CENTER);
            add(amountLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Transaction> list, Transaction t,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            directionLabel.setIcon(t.isCredit() ? MONEY_IN : MONEY_OUT);   // money in or out of the account
            descriptionLabel.setText(t.getDescription());
            detailLabel.setText(t.getType() + "  ·  Acc " + t.getAccountNumber() + "  ·  " + t.getTimestamp());
            amountLabel.setText((t.isCredit() ? "+ " : "- ") + BankService.money(t.getAmount()));
            amountLabel.setForeground(t.isCredit() ? Theme.SUCCESS : Theme.DANGER);
            setBackground(isSelected ? Theme.PRIMARY_SOFT : Theme.SURFACE);
            return this;
        }
    }
}
