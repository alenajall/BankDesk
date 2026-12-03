package bankdesk.ui.components;

import bankdesk.service.BankService;
import bankdesk.ui.Icons;
import bankdesk.ui.Theme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/** A dashboard card showing one number and an icon. The number counts up smoothly when it changes. */
public class StatCard extends CardPanel {

    private final JLabel valueLabel = new JLabel("0");
    private final JLabel captionLabel = new JLabel(" ");
    private final boolean isMoney;
    private double shownValue = 0;
    private double targetValue = 0;
    private final Timer countTimer;

    public StatCard(String title, String caption, char icon, Color accent, boolean isMoney) {
        super(new BorderLayout(12, 0));
        this.isMoney = isMoney;

        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(Theme.font(Font.BOLD, 11));
        titleLabel.setForeground(Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.font(Font.BOLD, 26));
        valueLabel.setForeground(Theme.TEXT);
        captionLabel.setText(caption);
        captionLabel.setFont(Theme.font(Font.PLAIN, 12));
        captionLabel.setForeground(Theme.TEXT_MUTED);

        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.add(titleLabel);
        column.add(Box.createVerticalStrut(8));
        column.add(valueLabel);
        column.add(Box.createVerticalStrut(4));
        column.add(captionLabel);
        add(column, BorderLayout.CENTER);

        JLabel iconLabel = new JLabel(Icons.chip(icon, 22, 42, accent));
        iconLabel.setVerticalAlignment(JLabel.TOP);   // icon in the top-right corner
        add(iconLabel, BorderLayout.EAST);

        getAccessibleContext().setAccessibleName(title);
        countTimer = new Timer(16, e -> stepCount());
    }

    /** Animates from the current number to the new one. */
    public void setValue(double value) {
        targetValue = value;
        getAccessibleContext().setAccessibleDescription(format(value));
        countTimer.start();
    }

    public void setCaption(String caption) {
        captionLabel.setText(caption);
    }

    private void stepCount() {
        shownValue += (targetValue - shownValue) * 0.15;
        if (Math.abs(targetValue - shownValue) < 0.5) {
            shownValue = targetValue;
            countTimer.stop();
        }
        valueLabel.setText(format(shownValue));
    }

    private String format(double value) {
        return isMoney ? BankService.money(value) : String.format("%,d", Math.round(value));
    }
}
