package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A white rounded "card" with a soft shadow (extends JPanel).
 * Call makeClickable() to give it a hover glow and make it work like a button (mouse AND keyboard).
 */
public class CardPanel extends JPanel {

    private static final int ARC = 18;

    private float hoverProgress = 0f;
    private boolean highlighted = false;
    private Timer hoverTimer;

    public CardPanel(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBackground(Theme.SURFACE);
        setBorder(new EmptyBorder(20, 22, 22, 22));
    }

    /** Turns the card into an interactive tile that runs onClick when clicked or when Enter/Space is pressed. */
    public void makeClickable(String accessibleName, Runnable onClick) {
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);
        getAccessibleContext().setAccessibleName(accessibleName);
        hoverTimer = new Timer(15, e -> stepHoverAnimation());

        // MouseListener: glow on hover, run the action on click.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { setHighlighted(true); }

            @Override
            public void mouseExited(MouseEvent e) { setHighlighted(false); }

            @Override
            public void mouseClicked(MouseEvent e) { onClick.run(); }
        });

        // Keyboard users get the same glow when the card has focus...
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { setHighlighted(true); }

            @Override
            public void focusLost(FocusEvent e) { setHighlighted(false); }
        });

        // ...and can activate it with Enter or Space (key bindings).
        AbstractAction activate = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) { onClick.run(); }
        };
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "activate");
        getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "activate");
        getActionMap().put("activate", activate);
    }

    private void setHighlighted(boolean on) {
        highlighted = on;
        hoverTimer.start();
    }

    private void stepHoverAnimation() {
        float target = highlighted ? 1f : 0f;
        hoverProgress += (target - hoverProgress) * 0.2f;
        if (Math.abs(target - hoverProgress) < 0.02f) {
            hoverProgress = target;
            hoverTimer.stop();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();

        // Soft shadow: a few transparent layers. It grows a little on hover ("lift" effect).
        int shadowSize = 3 + Math.round(hoverProgress * 3);
        for (int i = shadowSize; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, 22 + Math.round(hoverProgress * 10)));   // black shadow, it shows on dark pages too
            g2.fillRoundRect(shadowSize - i, shadowSize - i + 2, w - 2 * (shadowSize - i), h - 2 * (shadowSize - i) - 2, ARC + i, ARC + i);
        }

        // Card body and border (border turns blue on hover/focus).
        g2.setColor(getBackground());
        g2.fillRoundRect(3, 1, w - 7, h - 6, ARC, ARC);
        g2.setColor(Theme.blend(Theme.BORDER, Theme.PRIMARY, hoverProgress));
        g2.setStroke(new BasicStroke(hoverProgress > 0.5f ? 1.5f : 1f));
        g2.drawRoundRect(3, 1, w - 7, h - 6, ARC, ARC);
        g2.dispose();
    }
}
