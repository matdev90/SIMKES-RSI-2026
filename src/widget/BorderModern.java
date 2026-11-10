package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

public class BorderModern extends AbstractBorder implements Border {

    private static final long serialVersionUID = 1L;
    private final TextBox textBox;

    public BorderModern(TextBox tb) {
        this.textBox = tb;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        if (textBox == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean aktif = textBox.isEnabled() && textBox.isEditable();
            boolean fokus = aktif && textBox.isFocusOwner();
            float arc = textBox.radius * 2f;

            if (fokus) {
                g2.setColor(alpha(textBox.warnaAksen, 60));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc + 1, arc + 1));
            }

            Color garis;
            if (!textBox.isEnabled()) {
                garis = alpha(textBox.warnaBorder, 130);
            } else if (fokus) {
                garis = textBox.warnaAksen;
            } else if (textBox.hover && aktif) {
                garis = new Color(0x6F8578);
            } else {
                garis = textBox.warnaBorder;
            }
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 1.5f, y + 1.5f, w - 3, h - 3, arc, arc));
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(4, 8, 4, 8);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(4, 8, 4, 8);
        return insets;
    }

    private static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
