package bankdesk.ui;

import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the BankDesk logo images from assets/icons.
 * The logo is the "building-bank" icon from Tabler Icons (MIT License, see assets/icons/TABLER-ICONS-LICENSE.txt).
 * If the files are missing the app still runs, just without a logo.
 */
public final class AppImages {

    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};
    private static final List<Image> ICONS = loadIcons();

    private AppImages() { }

    /** Every size of the logo. Windows picks the best one for the title bar, taskbar and Alt+Tab. */
    public static List<Image> windowIcons() {
        return ICONS;
    }

    /**
     * The logo at the given size (in screen points), or null if the images are missing.
     * It also holds bigger copies for 125%, 150% and 200% display scaling, and Java picks the sharpest one.
     */
    public static Icon logo(int size) {
        if (ICONS.isEmpty()) {
            return null;
        }
        BufferedImage largest = (BufferedImage) ICONS.get(ICONS.size() - 1);
        double[] screenScales = {1, 1.25, 1.5, 2};
        Image[] copies = new Image[screenScales.length];
        for (int i = 0; i < screenScales.length; i++) {
            copies[i] = shrink(largest, (int) Math.round(size * screenScales[i]));
        }
        return new ImageIcon(new BaseMultiResolutionImage(copies));
    }

    private static List<Image> loadIcons() {
        List<Image> icons = new ArrayList<>();
        for (int size : SIZES) {
            File file = new File("assets/icons/bankdesk-" + size + ".png");
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    throw new IOException("not a PNG image");
                }
                icons.add(image);
            } catch (IOException e) {
                System.err.println("Logo image not loaded (" + file + "): " + e.getMessage());
                return new ArrayList<>();
            }
        }
        return icons;
    }

    /** High-quality downscale: area averaging blends pixels instead of dropping them, so thin lines stay smooth. */
    private static BufferedImage shrink(BufferedImage source, int pixels) {
        Image smooth = source.getScaledInstance(pixels, pixels, Image.SCALE_AREA_AVERAGING);
        BufferedImage result = new BufferedImage(pixels, pixels, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(smooth, 0, 0, null);
        g.dispose();
        return result;
    }
}
