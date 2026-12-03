package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.JButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * A custom button (INHERITANCE: extends JButton) with rounded corners,
 * a smooth color fade on hover, a pressed effect, and a visible keyboard-focus ring.
 * Subclasses change the look by OVERRIDING paintBackground() (POLYMORPHISM).
 */
public class RoundedButton extends JButton {

    protected static final int ARC = 12;

    private final Color normalColor;
    private final Color hoverColor;
    private float hoverProgress = 0f;   // 0 = not hovered, 1 = fully hovered
    private boolean mouseInside = false;
    private final Timer animationTimer;

    public RoundedButton(String text, Color normalColor, Color hoverColor, Color textColor) {
        super(text);
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        setForeground(textColor);
        setFont(Theme.font(Font.BOLD, 13));
        setBorder(new EmptyBorder(10, 18, 10, 18));
        setContentAreaFilled(false);   // we paint the background ourselves
        setFocusPainted(false);        // we paint our own focus ring
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Runs about 60 times a second while the hover color is changing.
        animationTimer = new Timer(15, e -> stepHoverAnimation());

        // MouseListener: start the fade-in / fade-out when the mouse enters or leaves.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseInside = true;
                animationTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseInside = false;
                animationTimer.start();
            }
        });

        // FocusListener: repaint so the focus ring appears/disappears for keyboard users.
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { repaint(); }

            @Override
            public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    /** Ready-made styles used across the app. */
    public static RoundedButton primary(String text) {
        return new RoundedButton(text, Theme.PRIMARY, Theme.PRIMARY_DARK, Theme.ON_PRIMARY);
    }

    public static RoundedButton success(String text) {
        return new RoundedButton(text, Theme.SUCCESS, Theme.SUCCESS_DARK, Theme.ON_PRIMARY);
    }

    public static RoundedButton danger(String text) {
        return new RoundedButton(text, Theme.DANGER, Theme.DANGER_DARK, Theme.ON_PRIMARY);
    }

    /** Moves hoverProgress a little closer to its target each tick (ease-out effect). */
    private void stepHoverAnimation() {
        float target = mouseInside ? 1f : 0f;
        hoverProgress += (target - hoverProgress) * 0.25f;
        if (Math.abs(target - hoverProgress) < 0.02f) {
            hoverProgress = target;
            animationTimer.stop();
        }
        repaint();
    }

    protected float getHoverProgress() {
        return hoverProgress;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        Color fill = isEnabled() ? Theme.blend(normalColor, hoverColor, hoverProgress) : Theme.BORDER;
        if (getModel().isPressed()) {
            fill = fill.darker();
        }
        paintBackground(g2, fill);
        if (isFocusOwner()) {
            g2.setColor(Theme.withAlpha(Theme.PRIMARY, 140));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, ARC + 2, ARC + 2);
        }
        g2.dispose();
        super.paintComponent(g);   // draws the text on top
    }

    /** Default look: a filled rounded rectangle. Subclasses override this. */
    protected void paintBackground(Graphics2D g2, Color fill) {
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
    }
}
