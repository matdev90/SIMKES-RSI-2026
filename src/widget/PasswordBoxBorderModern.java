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

public class PasswordBoxBorderModern extends AbstractBorder {

    private static final long serialVersionUID = 1L;
    private final PasswordBox passwordBox;

    public PasswordBoxBorderModern(PasswordBox pb) {
        this.passwordBox = pb;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean aktif = passwordBox.isEnabled() && passwordBox.isEditable();
            boolean fokus = aktif && passwordBox.isFocusOwner();
            float arc = PasswordBox.RADIUS * 2f;

            if (fokus) {
                g2.setColor(new Color(PasswordBox.AKSEN.getRed(), PasswordBox.AKSEN.getGreen(), PasswordBox.AKSEN.getBlue(), 80));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc + 1, arc + 1));
            }
            Color garis = !passwordBox.isEnabled() ? new Color(255, 255, 255, 60)
                    : fokus ? PasswordBox.AKSEN
                    : (passwordBox.hover && aktif) ? PasswordBox.HOVER
                    : PasswordBox.BORDER;
            // lapis 1: garis gelap tipis di luar (agar tetap terlihat di latar terang)
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(0, 0, 0, passwordBox.isEnabled() ? 70 : 35));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, arc + 1, arc + 1));
            // lapis 2: garis utama (putih / hijau saat fokus)
            g2.setColor(garis);
            g2.draw(new RoundRectangle2D.Float(x + 1.5f, y + 1.5f, w - 3, h - 3, arc, arc));
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return getBorderInsets(c, new Insets(0, 0, 0, 0));
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(3, 8, 3, passwordBox.ikonMata ? PasswordBox.LEBAR_IKON + 5 : 8);
        return insets;
    }
}