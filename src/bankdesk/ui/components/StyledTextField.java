package bankdesk.ui.components;

import bankdesk.ui.Theme;

import javax.swing.JTextField;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** A text field that shows grey hint text (placeholder) while it is empty, and can show a red error outline. */
public class StyledTextField extends JTextField {

    private final String placeholder;

    public StyledTextField(String placeholder) {
        this.placeholder = placeholder;
        setFont(Theme.font(Font.PLAIN, 14));
        getAccessibleContext().setAccessibleDescription(placeholder);

        // FocusListener: select the text on focus so it is easy to replace, and clear any error state.
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                selectAll();
                setError(false);
            }
        });
    }

    /** Red outline when the value is invalid (FlatLaf draws it). */
    public void setError(boolean error) {
        putClientProperty("JComponent.outline", error ? "error" : null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.smooth(g2);
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(getFont());
            Insets in = getInsets();
            int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(placeholder, in.left, y);
            g2.dispose();
        }
    }
}
