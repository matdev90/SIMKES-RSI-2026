package widget;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicTextFieldUI;

/**
 * Widget TextBox - versi self-contained TANPA anonymous/nested class.
 * Hasil compile: HANYA widget/TextBox.class (tidak ada TextBox$1, TextBox$2)
 *
 * Perubahan dari versi original:
 * - Hapus anonymous FocusAdapter (TextBox$1) -> override processFocusEvent()
 * - Hapus anonymous MouseAdapter (TextBox$2) -> override processMouseEvent()
 * - BorderModern dipindah ke file terpisah: widget/BorderModern.java
 *
 * @author RSISA
 */
public class TextBox extends JTextField {

    private static final long serialVersionUID = 2L;
    static final Color AKSEN_DEFAULT = new Color(0x16A05D);
    Color warnaAksen;
    Color warnaBorder;
    Color warnaNonAktif;
    String placeholder;
    int radius;
    boolean hover;

    public TextBox() {
        super();
        warnaAksen = AKSEN_DEFAULT;
        warnaBorder = new Color(0xA7B6AD);
        warnaNonAktif = new Color(0xFAFCFB);
        radius = 6;

        setFont(new Font("Tahoma", Font.PLAIN, 11));
        setForeground(new Color(0x1C2520));
        setBackground(Color.WHITE);
        setSelectionColor(new Color(0xCDEBDA));
        setSelectedTextColor(new Color(0x0E3B24));
        setCaretColor(warnaAksen);
        setDisabledTextColor(new Color(0x55625B));
        setHorizontalAlignment(LEFT);
        setOpaque(false);
        setBorder(new BorderModern(this));

        enableEvents(java.awt.AWTEvent.FOCUS_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK);
    }

    @Override
    public void updateUI() {
        setUI(new BasicTextFieldUI());
    }

    /**
     * Handle focus event tanpa anonymous FocusAdapter.
     * Menggantikan: addFocusListener(new FocusAdapter() {...})
     */
    @Override
    protected void processFocusEvent(FocusEvent e) {
        super.processFocusEvent(e);
        if (e.getID() == FocusEvent.FOCUS_GAINED || e.getID() == FocusEvent.FOCUS_LOST) {
            repaint();
        }
    }

    /**
     * Handle mouse event tanpa anonymous MouseAdapter.
     * Menggantikan: addMouseListener(new MouseAdapter() {...})
     */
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
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color latar = (!isEnabled() || !isEditable()) ? warnaNonAktif : getBackground();
            g2.setColor(latar);
            g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, radius * 2f, radius * 2f));
        } finally {
            g2.dispose();
        }

        super.paintComponent(g);

        if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !isFocusOwner()) {
            Graphics2D gp = (Graphics2D) g.create();
            try {
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(getFont().deriveFont(Font.ITALIC));
                gp.setColor(new Color(0xA3ADA8));
                Insets in = getInsets();
                FontMetrics fm = gp.getFontMetrics();
                int y = in.top + (getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, in.left, y);
            } finally {
                gp.dispose();
            }
        }
    }

    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String p) { placeholder = p; repaint(); }

    public Color getWarnaAksen() { return warnaAksen; }
    public void setWarnaAksen(Color c) { warnaAksen = c; setCaretColor(c); repaint(); }

    public Color getWarnaBorder() { return warnaBorder; }
    public void setWarnaBorder(Color c) { warnaBorder = c; repaint(); }

    public Color getWarnaNonAktif() { return warnaNonAktif; }
    public void setWarnaNonAktif(Color c) { warnaNonAktif = c; repaint(); }

    public int getRadius() { return radius; }
    public void setRadius(int r) { radius = r; repaint(); }
}