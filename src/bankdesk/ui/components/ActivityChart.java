package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A bar chart drawn with Java 2D: one bar per day. The bars grow up from the bottom when new data arrives. */
public class ActivityChart extends JPanel {

    private static final Color BAR = new Color(0x475569);   // slate; today's bar uses the gold Theme.PRIMARY
    private int[] values = new int[0];
    private String[] labels = new String[0];
    private float growProgress = 1f;   // 0 = bars flat, 1 = full height
    private final Timer growTimer;

    public ActivityChart() {
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Transactions per day");
        growTimer = new Timer(15, e -> {
            growProgress = Math.min(1f, growProgress + 0.06f);
            repaint();
            if (growProgress >= 1f) {
                ((Timer) e.getSource()).stop();
            }
        });
    }

    /** Shows new numbers. values and labels must be the same length; the last one is drawn as "today". */
    public void setData(int[] values, String[] labels) {
        this.values = values;
        this.labels = labels;
        // Screen readers get the numbers as text, because they cannot see the bars.
        StringBuilder description = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            description.append(labels[i]).append(": ").append(values[i]).append(i < values.length - 1 ? ", " : "");
        }
        getAccessibleContext().setAccessibleDescription(description.toString());
        growProgress = 0f;
        growTimer.restart();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (values.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.setFont(Theme.font(Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();

        int labelHeight = fm.getHeight() + 6;   // room for day names under the bars
        int top = fm.getHeight() + 4;           // room for the numbers above the tallest bar
        int chartHeight = getHeight() - top - labelHeight;
        int slotWidth = getWidth() / values.length;
        int barWidth = Math.min(44, (int) (slotWidth * 0.55));

        int max = 1;
        for (int v : values) {
            max = Math.max(max, v);
        }

        for (int i = 0; i < values.length; i++) {
            boolean today = i == values.length - 1;
            int barHeight = Math.round(chartHeight * values[i] / (float) max * growProgress);
            int x = i * slotWidth + (slotWidth - barWidth) / 2;
            int y = top + chartHeight - barHeight;

            g2.setColor(today ? Theme.PRIMARY : BAR);
            g2.fillRoundRect(x, y, barWidth, Math.max(barHeight, 2), 8, 8);

            String number = String.valueOf(values[i]);
            g2.setColor(today ? Theme.PRIMARY_DARK : Theme.TEXT_MUTED);
            g2.drawString(number, x + (barWidth - fm.stringWidth(number)) / 2, y - 5);

            g2.setColor(today ? Theme.TEXT : Theme.TEXT_MUTED);
            g2.drawString(labels[i], x + (barWidth - fm.stringWidth(labels[i])) / 2, getHeight() - 4);
        }

        // Base line under the bars.
        g2.setColor(Theme.BORDER);
        g2.drawLine(0, top + chartHeight, getWidth(), top + chartHeight);
        g2.dispose();
    }
}
