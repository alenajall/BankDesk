package bankdesk.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;

/**
 * One place for every color and font, so all screens look consistent.
 * BankDesk uses a dark "navy and gold" theme: three layers of navy (sidebar, page, cards) and one gold accent.
 * Text colors were chosen to pass WCAG AA contrast (at least 4.5 : 1) on the dark cards.
 */
public final class Theme {

    private Theme() { }

    // Surfaces, darkest to lightest: sidebar, page background, cards.
    public static final Color SIDEBAR = new Color(0x0B1120);
    public static final Color SIDEBAR_HOVER = new Color(0x1A2335);
    public static final Color SIDEBAR_TEXT = new Color(0xCBD5E1);
    public static final Color BACKGROUND = new Color(0x0F172A);
    public static final Color SURFACE = new Color(0x1E293B);
    public static final Color SURFACE_ALT = new Color(0x243247);
    public static final Color SURFACE_HOVER = new Color(0x2C3D57);
    public static final Color BORDER = new Color(0x334155);

    // Brand accent: gold. Text on gold is dark navy (ON_PRIMARY) because white on gold is hard to read.
    public static final Color PRIMARY = new Color(0xF59E0B);
    public static final Color PRIMARY_DARK = new Color(0xFBBF24);    // hover shade, and gold text on cards
    public static final Color PRIMARY_SOFT = new Color(0x2F4260);    // selected table rows (slate blue: gold tints look brown on navy)
    public static final Color ON_PRIMARY = new Color(0x0F172A);

    // Text
    public static final Color TEXT = new Color(0xF1F5F9);
    public static final Color TEXT_MUTED = new Color(0x94A3B8);

    // Meaning colors (bright enough to read on the dark cards; buttons in these colors use dark text)
    public static final Color SUCCESS = new Color(0x34D399);
    public static final Color SUCCESS_DARK = new Color(0x6EE7B7);
    public static final Color WARNING = new Color(0xFB923C);
    public static final Color DANGER = new Color(0xF87171);
    public static final Color DANGER_DARK = new Color(0xFCA5A5);
    public static final Color VIOLET = new Color(0xA78BFA);
    public static final Color INFO = new Color(0x60A5FA);

    private static final String FONT_FAMILY = pickFontFamily();
    private static final String MONO_FAMILY = isInstalled("Consolas") ? "Consolas" : Font.MONOSPACED;

    /** Uses Segoe UI on Windows, and the default sans-serif font elsewhere. */
    private static String pickFontFamily() {
        return isInstalled("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
    }

    private static boolean isInstalled(String family) {
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        return Arrays.asList(installed).contains(family);
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    /** Fixed-width font (every letter equally wide), used for receipts so the columns line up. */
    public static Font monoFont(int size) {
        return new Font(MONO_FAMILY, Font.PLAIN, size);
    }

    /** Mixes two colors. amount 0 = all "from", amount 1 = all "to". Used for smooth hover animations. */
    public static Color blend(Color from, Color to, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        return new Color(
                Math.round(from.getRed() + (to.getRed() - from.getRed()) * a),
                Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * a),
                Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * a));
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    /** Smooth edges for custom-painted shapes and text. */
    public static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
