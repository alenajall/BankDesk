package bankdesk.ui.components;

import bankdesk.ui.Icons;
import bankdesk.ui.Theme;

import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;

/** Navigation button for the dark sidebar: an icon and a label. Shows a highlighted pill and a bar when it is the current page. */
public class SidebarButton extends RoundedButton {

    private final char iconCode;
    private boolean selected;

    public SidebarButton(String text, char iconCode) {
        super(text, Theme.SIDEBAR, Theme.SIDEBAR_HOVER, Theme.SIDEBAR_TEXT);
        this.iconCode = iconCode;
        setIcon(Icons.get(iconCode, 20, Theme.SIDEBAR_TEXT));
        setIconTextGap(14);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Theme.font(Font.PLAIN, 14));
        setBorder(new EmptyBorder(11, 18, 11, 16));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    }

    public void setCurrentPage(boolean selected) {
        this.selected = selected;
        setForeground(selected ? Color.WHITE : Theme.SIDEBAR_TEXT);
        setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 14));
        setIcon(Icons.get(iconCode, 20, selected ? Theme.PRIMARY : Theme.SIDEBAR_TEXT));   // gold icon on the open page
        // Screen readers announce which page is open.
        getAccessibleContext().setAccessibleDescription(selected ? "Current page" : "Go to page");
        repaint();
    }

    @Override
    protected void paintBackground(Graphics2D g2, Color fill) {
        if (selected) {
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
        } else {
            super.paintBackground(g2, fill);
        }
    }
}
