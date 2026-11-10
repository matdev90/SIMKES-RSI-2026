package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

/**
 * TextArea modern untuk SIMRS Khanza, tampilannya SAMA dengan widget.TextBox.
 * <p>
 * Karena TextArea selalu dibungkus ScrollPane, border rounded dipasang otomatis
 * ke ScrollPane pembungkusnya (apa pun border lamanya), sehingga:
 * <ul>
 *   <li>Kotak rounded, border tipis, warna sama persis dengan TextBox</li>
 *   <li>Fokus: border hijau + ring lembut; hover: border lebih gelap</li>
 *   <li>Non-editable / disabled: latar hampir putih, teks tetap terbaca</li>
 *   <li>Scrollbar tipis modern (sama dengan widget.ScrollPane)</li>
 *   <li>Seleksi hijau muda, caret hijau, placeholder opsional</li>
 * </ul>
 * Drop-in: konstruktor sama, extends JTextArea. Kompatibel Java 8.
 *
 * @author usu (dimodernkan)
 */
public class TextArea extends JTextArea {

    private static final long serialVersionUID = 2L;

    // warna & ukuran disamakan dengan widget.TextBox
    static final Color AKSEN    = new Color(0x16A05D);
    static final Color BORDER   = new Color(0xA7B6AD);
    static final Color HOVER    = new Color(0x6F8578);
    static final Color NONAKTIF = new Color(0xFAFCFB);
    static final int   RADIUS   = 6;

    private String placeholder;
    boolean hover;

    public TextArea() {
        super();
        setOpaque(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setBorder(new EmptyBorder(4, 6, 4, 6));
        setFont(new Font("Tahoma", Font.PLAIN, 11));
        setSelectionColor(new Color(0xCDEBDA));
        setSelectedTextColor(new Color(0x0E3B24));
        setCaretColor(AKSEN);
        setForeground(new Color(0x1C2520));
        setDisabledTextColor(new Color(0x55625B));
        setBackground(Color.WHITE);

        enableEvents(java.awt.AWTEvent.FOCUS_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK);
    }

    // ------------------------------------------------------------------ pasang gaya ke ScrollPane

    @Override
    public void addNotify() {
        super.addNotify();
        JScrollPane sp = scrollPane();
        if (sp != null && !(sp.getBorder() instanceof TextAreaBorderTextArea)) {
            sp.setBorder(new TextAreaBorderTextArea(this));
            sp.setOpaque(false);
            sp.setViewportBorder(null);
            JViewport vp = sp.getViewport();
            vp.setOpaque(false);
            vp.setScrollMode(JViewport.SIMPLE_SCROLL_MODE);   // aman untuk viewport transparan
            sp.getVerticalScrollBar().setUI(new ScrollPane.ModernScrollBarUI());
            sp.getHorizontalScrollBar().setUI(new ScrollPane.ModernScrollBarUI());
            sp.getVerticalScrollBar().setOpaque(false);
            sp.getHorizontalScrollBar().setOpaque(false);
            sp.addMouseListener(new TextAreaScrollMouseListener(this));
            sp.getVerticalScrollBar().addMouseListener(new TextAreaScrollMouseListener(this));
        }
    }

    private JScrollPane scrollPane() {
        Container p = getParent();
        if (p instanceof JViewport && p.getParent() instanceof JScrollPane) {
            return (JScrollPane) p.getParent();
        }
        return null;
    }

    void repaintBungkus() {
        JScrollPane sp = scrollPane();
        if (sp != null) {
            sp.repaint();
        } else {
            repaint();
        }
    }

    @Override
    protected void processFocusEvent(FocusEvent e) {
        super.processFocusEvent(e);
        if (e.getID() == FocusEvent.FOCUS_GAINED || e.getID() == FocusEvent.FOCUS_LOST) {
            repaintBungkus();
        }
    }

    @Override
    protected void processMouseEvent(MouseEvent e) {
        super.processMouseEvent(e);
        int id = e.getID();
        if (id == MouseEvent.MOUSE_ENTERED) {
            hover = true;
            repaintBungkus();
        } else if (id == MouseEvent.MOUSE_EXITED) {
            hover = false;
            repaintBungkus();
        }
    }

    // ------------------------------------------------------------------ painting

    @Override
    protected void paintComponent(Graphics g) {
        // bila TIDAK dibungkus scrollpane, latar non-aktif digambar sendiri
        if (scrollPane() == null && (!isEnabled() || !isEditable())) {
            g.setColor(NONAKTIF);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        super.paintComponent(g);

        if (placeholder != null && !placeholder.isEmpty() && getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(getFont().deriveFont(Font.ITALIC));
                g2.setColor(new Color(0xA3ADA8));
                Insets in = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(placeholder, in.left, in.top + fm.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }

    // ------------------------------------------------------------------ properti

    public String getPlaceholder() { return placeholder; }
    public void setPlaceholder(String p) { placeholder = p; repaint(); }
    
    // Package-private accessors for listener/border classes
    boolean isHover() { return hover; }
    void setHover(boolean h) { this.hover = h; }
    Color getAksen() { return AKSEN; }
    Color getBorderColor() { return BORDER; }
    Color getHoverColor() { return HOVER; }
    Color getNonaktif() { return NONAKTIF; }
    int getRadius() { return RADIUS; }
}