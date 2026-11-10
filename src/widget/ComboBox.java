package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

@SuppressWarnings({"rawtypes", "unchecked"})
public final class ComboBox extends JComboBox {

    private static final long serialVersionUID = 2L;
    static final Color AKSEN     = new Color(0x16A05D);
    static final Color BORDER    = new Color(0xA7B6AD);
    static final Color HOVER     = new Color(0x6F8578);
    static final Color NONAKTIF  = new Color(0xFAFCFB);
    static final Color PEMISAH   = new Color(0xD3DDD7);
    static final Color TINT      = new Color(0xE8F5EE);
    static final Color TEKS      = new Color(50, 50, 50);
    static final Color TEKS_OFF  = new Color(0x55625B);
    static final Color PILIH_BG  = new Color(0xD5EFE0);
    static final Color PILIH_FG  = new Color(0x0E3B24);
    static final int   RADIUS    = 6;

    boolean hover;

    public ComboBox() {
        super();
        setFont(new Font("Tahoma", Font.PLAIN, 11));
        setBackground(Color.WHITE);
        setForeground(TEKS);
        setOpaque(false);
        setBorder(new ComboBoxBorderModern(this));
        setRenderer(new ComboBoxRendererItem());
        setMaximumRowCount(12);

        enableEvents(java.awt.AWTEvent.MOUSE_EVENT_MASK | java.awt.AWTEvent.FOCUS_EVENT_MASK);
    }

    @Override
    public void updateUI() {
        setUI(new ComboBoxModernUI());
    }

    boolean fokus() {
        if (!isEnabled()) {
            return false;
        }
        return isFocusOwner() || (isEditable() && getEditor().getEditorComponent().isFocusOwner());
    }

    @Override
    protected void processMouseEvent(MouseEvent e) {
        super.processMouseEvent(e);
        int id = e.getID();
        if (id == MouseEvent.MOUSE_ENTERED) {
            hover = true;
            repaint();
        } else if (id == MouseEvent.MOUSE_EXITED) {
            hover = false;
            repaint();
        }
    }

    @Override
    protected void processFocusEvent(FocusEvent e) {
        super.processFocusEvent(e);
        if (e.getID() == FocusEvent.FOCUS_GAINED || e.getID() == FocusEvent.FOCUS_LOST) {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? getBackground() : NONAKTIF);
            g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, RADIUS * 2f, RADIUS * 2f));
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}