package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A small notification that slides up in the bottom-right corner, waits, then slides away. */
public class Toast extends JPanel {

    private static final int SLIDE_MS = 250;
    private static final int VISIBLE_MS = 2600;

    private final Color accent;

    private Toast(String message, Color accent) {
        super(new BorderLayout());
        this.accent = accent;
        setOpaque(false);
        setBorder(new EmptyBorder(14, 26, 14, 20));
        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(Theme.font(Font.BOLD, 13));
        add(label, BorderLayout.CENTER);
        getAccessibleContext().setAccessibleName(message);
    }

    /** Shows a toast over the window that contains anyComponent. */
    public static void show(Component anyComponent, String message, Color accent) {
        JRootPane root = SwingUtilities.getRootPane(anyComponent);
        if (root == null) {
            return;
        }
        JLayeredPane layers = root.getLayeredPane();
        Toast toast = new Toast(message, accent);
        Dimension size = toast.getPreferredSize();
        toast.setSize(size);
        toast.setLocation(layers.getWidth() - size.width - 24, layers.getHeight());
        layers.add(toast, JLayeredPane.POPUP_LAYER);
        toast.startAnimation(layers);
    }

    /** One Timer drives the whole life of the toast: slide in, stay, slide out, remove. */
    private void startAnimation(JLayeredPane layers) {
        long startTime = System.currentTimeMillis();
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            float shown;   // 0 = hidden below the window, 1 = fully visible
            if (elapsed < SLIDE_MS) {
                shown = elapsed / (float) SLIDE_MS;
            } else if (elapsed < SLIDE_MS + VISIBLE_MS) {
                shown = 1f;
            } else if (elapsed < 2 * SLIDE_MS + VISIBLE_MS) {
                shown = 1f - (elapsed - SLIDE_MS - VISIBLE_MS) / (float) SLIDE_MS;
            } else {
                timer.stop();
                layers.remove(this);
                layers.repaint();
                return;
            }
            float eased = 1 - (1 - shown) * (1 - shown) * (1 - shown);   // ease-out curve
            int hiddenY = layers.getHeight();
            int shownY = layers.getHeight() - getHeight() - 52;
            setLocation(layers.getWidth() - getWidth() - 24, Math.round(hiddenY + (shownY - hiddenY) * eased));
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.setColor(Theme.SIDEBAR);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.setColor(accent);
        g2.fillOval(12, getHeight() / 2 - 4, 8, 8);
        g2.dispose();
    }
}
