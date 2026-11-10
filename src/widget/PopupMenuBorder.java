package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.border.AbstractBorder;

public class PopupMenuBorder extends AbstractBorder {

    private static final long serialVersionUID = 2L;
    private static final int R = PopupMenu.ARC / 2;
    private static final BufferedImage SUDUT = buatSudut();

    private static BufferedImage buatSudut() {
        BufferedImage img = new BufferedImage(R * 2, R * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        gambarHalus(g2, PopupMenu.LATAR, 0, 0, R * 2, R * 2);
        g2.dispose();
        return img;
    }

    private static void gambarHalus(Graphics2D g2, Color latar, int x, int y, int w, int h) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(latar);
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, PopupMenu.ARC, PopupMenu.ARC));
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(PopupMenu.GARIS);
        g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, PopupMenu.ARC, PopupMenu.ARC));
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        boolean kotak = c instanceof JComponent
                && Boolean.TRUE.equals(((JComponent) c).getClientProperty(PopupMenu.KOTAK));
        Color latar = c.getBackground() != null ? c.getBackground() : PopupMenu.LATAR;
        if (kotak) {
            g.setColor(latar.getAlpha() == 255 ? latar : PopupMenu.LATAR_PEJAL);
            g.fillRect(x, y, w, h);
            g.setColor(PopupMenu.GARIS);
            g.drawRect(x, y, w - 1, h - 1);
            return;
        }
        if (!PopupMenu.LATAR.equals(latar) || w < R * 2 || h < R * 2) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                gambarHalus(g2, latar, x, y, w, h);
            } finally {
                g2.dispose();
            }
            return;
        }

        g.setColor(latar);
        g.fillRect(x + R, y, w - R * 2, h);
        g.fillRect(x, y + R, R, h - R * 2);
        g.fillRect(x + w - R, y + R, R, h - R * 2);

        g.setColor(PopupMenu.GARIS);
        g.fillRect(x + R, y, w - R * 2, 1);
        g.fillRect(x + R, y + h - 1, w - R * 2, 1);
        g.fillRect(x, y + R, 1, h - R * 2);
        g.fillRect(x + w - 1, y + R, 1, h - R * 2);

        int x2 = x + w - R;
        int y2 = y + h - R;
        g.drawImage(SUDUT, x, y, x + R, y + R, 0, 0, R, R, null);
        g.drawImage(SUDUT, x2, y, x + w, y + R, R, 0, R * 2, R, null);
        g.drawImage(SUDUT, x, y2, x + R, y + h, 0, R, R, R * 2, null);
        g.drawImage(SUDUT, x2, y2, x + w, y + h, R, R, R * 2, R * 2, null);
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(6, 4, 6, 4);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(6, 4, 6, 4);
        return insets;
    }
}