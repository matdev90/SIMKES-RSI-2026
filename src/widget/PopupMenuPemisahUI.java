package widget;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;
import javax.swing.plaf.SeparatorUI;

public class PopupMenuPemisahUI extends SeparatorUI {

    @Override
    public void paint(Graphics g, JComponent c) {
        g.setColor(PopupMenu.PEMISAH);
        g.fillRect(8, c.getHeight() / 2, c.getWidth() - 16, 1);
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(0, 9);
    }

    @Override
    public Dimension getMaximumSize(JComponent c) {
        return new Dimension(Short.MAX_VALUE, 9);
    }
}