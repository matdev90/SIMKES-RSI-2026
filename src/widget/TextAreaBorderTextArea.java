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

public class TextAreaBorderTextArea extends AbstractBorder {

    private static final long serialVersionUID = 1L;
    private final TextArea textArea;

    public TextAreaBorderTextArea(TextArea ta) {
        this.textArea = ta;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float arc = textArea.getRadius() * 2f;
            boolean aktif = textArea.isEnabled() && textArea.isEditable();
            boolean fokus = aktif && textArea.isFocusOwner();

            // latar (dipakai karena scrollpane & viewport transparan)
            g2.setColor(aktif ? textArea.getBackground() : textArea.getNonaktif());
            g2.fill(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc, arc));

            if (fokus) {
                g2.setColor(new Color(textArea.getAksen().getRed(), textArea.getAksen().getGreen(), textArea.getAksen().getBlue(), 60));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(x + 1, y + 1, w - 2, h - 2, arc + 1, arc + 1));
            }
            Color garis = !textArea.isEnabled() ? new Color(textArea.getBorderColor().getRed(), textArea.getBorderColor().getGreen(), textArea.getBorderColor().getBlue(), 130)
                    : fokus ? textArea.getAksen()
                    : (textArea.isHover() && aktif) ? textArea.getHoverColor()
                    : textArea.getBorderColor();
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 1.5f, y + 1.5f, w - 3, h - 3, arc, arc));
        } finally {
            g2.dispose();
        }
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(3, 3, 3, 3);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(3, 3, 3, 3);
        return insets;
    }
}