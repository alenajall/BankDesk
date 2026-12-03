package bankdesk.ui;

import javax.swing.Icon;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.File;
import java.io.IOException;

/**
 * Line icons from the Tabler Icons font (MIT License, see assets/icons/TABLER-ICONS-LICENSE.txt).
 * Each icon is one character of the font, so it stays sharp at any size and any display scaling.
 * If the font file is missing the app still runs, just without icons (get() returns null).
 */
public final class Icons {

    // Character codes from the Tabler Icons font.
    public static final char DASHBOARD = '\uf02c';
    public static final char USERS = '\uebf2';
    public static final char EXCHANGE = '\uf1f4';
    public static final char BANKNOTE = '\uee25';
    public static final char HELP = '\uf91d';
    public static final char LOGOUT = '\ueba8';
    public static final char USER_PLUS = '\ueb4b';
    public static final char LOAN_FILE = '\uefe0';
    public static final char WALLET = '\ueb75';
    public static final char COINS = '\uf65d';
    public static final char CLOCK = '\uf319';
    public static final char MONEY_IN = '\uea13';    // arrow down-left
    public static final char MONEY_OUT = '\uea24';   // arrow up-right
    public static final char CARD = '\uea84';

    private static final Font FONT = loadFont();

    private Icons() { }

    /** A plain icon in one color, or null if the icon font is missing. */
    public static Icon get(char code, int size, Color color) {
        return FONT == null ? null : new GlyphIcon(String.valueOf(code), FONT.deriveFont((float) size), color, null, size);
    }

    /** An icon on a soft round tile of the same color (like the icon "chips" in modern dashboards). */
    public static Icon chip(char code, int iconSize, int tileSize, Color color) {
        return FONT == null ? null
                : new GlyphIcon(String.valueOf(code), FONT.deriveFont((float) iconSize), color, Theme.withAlpha(color, 30), tileSize);
    }

    /** A person's initials in dark text on a round gold tile, used as a profile picture. */
    public static Icon avatar(String initials, int size) {
        return new GlyphIcon(initials, Theme.font(Font.BOLD, size * 2 / 5), Theme.ON_PRIMARY, Theme.PRIMARY, size);
    }

    private static Font loadFont() {
        File file = new File("assets/fonts/tabler-icons.ttf");
        try {
            return Font.createFont(Font.TRUETYPE_FONT, file);
        } catch (FontFormatException | IOException e) {
            System.err.println("Icon font not loaded (" + file + "): " + e.getMessage());
            return null;
        }
    }

    /** Draws a short text (one icon character, or initials) centered in a square, optionally on a round tile. */
    private static class GlyphIcon implements Icon {

        private final String glyph;
        private final Font font;
        private final Color color;
        private final Color tile;
        private final int boxSize;

        GlyphIcon(String glyph, Font font, Color color, Color tile, int boxSize) {
            this.glyph = glyph;
            this.font = font;
            this.color = color;
            this.tile = tile;
            this.boxSize = boxSize;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.smooth(g2);
            if (tile != null) {
                g2.setColor(tile);
                g2.fillRoundRect(x, y, boxSize, boxSize, boxSize / 2, boxSize / 2);
            }
            g2.setFont(font);
            g2.setColor(color);
            FontMetrics fm = g2.getFontMetrics();
            int textX = x + (boxSize - fm.stringWidth(glyph)) / 2;
            int textY = y + (boxSize - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(glyph, textX, textY);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return boxSize;
        }

        @Override
        public int getIconHeight() {
            return boxSize;
        }
    }
}
