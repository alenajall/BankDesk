package bankdesk.ui.components;

import bankdesk.ui.Theme;

import java.awt.Color;
import java.awt.Graphics2D;

/** A secondary button: white with a thin border. Only the background painting is different. */
public class OutlineButton extends RoundedButton {

    public OutlineButton(String text) {
        super(text, Theme.SURFACE, Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK);
    }

    @Override
    protected void paintBackground(Graphics2D g2, Color fill) {
        // Disabled: sink into the page background, so it never looks lighter (more clickable) than an enabled button.
        g2.setColor(isEnabled() ? fill : Theme.BACKGROUND);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.setColor(Theme.blend(Theme.BORDER, Theme.PRIMARY, getHoverProgress()));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
    }
}
