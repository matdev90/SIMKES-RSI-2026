package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class ComboBoxTombolPanah extends JButton {

    private static final long serialVersionUID = 1L;

    public ComboBoxTombolPanah() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder());
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(20, 20);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Component parent = getParent();
            boolean aktif = parent == null || parent.isEnabled();

            if (aktif && getModel().isRollover()) {
                g2.setColor(ComboBox.TINT);
                g2.fill(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, ComboBox.RADIUS * 2f - 3, ComboBox.RADIUS * 2f - 3));
            }

            g2.setColor(ComboBox.PEMISAH);
            g2.drawLine(0, 3, 0, h - 4);

            float cx = w / 2f + 0.5f;
            float cy = h / 2f + 0.5f;
            Path2D chevron = new Path2D.Float();
            chevron.moveTo(cx - 4, cy - 2);
            chevron.lineTo(cx, cy + 2);
            chevron.lineTo(cx + 4, cy - 2);
            g2.setColor(aktif ? new Color(0x3E4B44) : new Color(0xB3BCB7));
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(chevron);
        } finally {
            g2.dispose();
        }
    }
}