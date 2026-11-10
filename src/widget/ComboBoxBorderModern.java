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

public class ComboBoxBorderModern extends AbstractBorder {

    private static final long serialVersionUID = 1L;
    private final ComboBox comboBox;

    public ComboBoxBorderModern(ComboBox cb) {
        this.comboBox = cb;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float arc = ComboBox.RADIUS * 2f;
            boolean f = comboBox.fokus() || comboBox.isPopupVisible();

            if (f) {
                g2.setColor(new Color(ComboBox.AKSEN.getRed(), ComboBox.AKSEN.getGreen(), ComboBox.AKSEN.getBlue(), 60));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc + 1, arc + 1));
            }
            Color garis = !comboBox.isEnabled() ? new Color(0xC9D3CD)
                    : f ? ComboBox.AKSEN
                    : comboBox.hover ? ComboBox.HOVER
                    : ComboBox.BORDER;
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 1.5f, y + 1.5f, w - 3, h - 3, arc, arc));
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(2, 2, 2, 3);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(2, 2, 2, 3);
        return insets;
    }
}