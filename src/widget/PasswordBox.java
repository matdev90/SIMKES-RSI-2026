package widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPasswordField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicPasswordFieldUI;

public class PasswordBox extends JPasswordField {
    private static final long serialVersionUID = 2L;

    static final Color AKSEN    = new Color(0x3DDC84);                  
    static final Color BORDER   = new Color(255, 255, 255, 150);
    static final Color HOVER    = new Color(255, 255, 255, 200);
    static final Color IKON     = new Color(22, 160, 93);            
    static final Color IKON_AKTIF = new Color(12, 110, 62);        
    static final char  TITIK    = '•';
    static final int   RADIUS   = 6;
    static final int   LEBAR_IKON = 22;

    boolean hover;
    private boolean hoverIkon;
    boolean tampilkan;
    boolean ikonMata;

    public PasswordBox() {
        super();
        ikonMata = true;
        setFont(new Font("Tahoma", Font.BOLD, 12));
        setForeground(Color.WHITE);
        setSelectionColor(new Color(255, 255, 255, 90));
        setSelectedTextColor(Color.WHITE);
        setCaretColor(Color.WHITE);
        setDisabledTextColor(new Color(255, 255, 255, 110));
        setHorizontalAlignment(LEFT);
        setEchoChar(TITIK);
        setOpaque(false);
        setBorder(new PasswordBoxBorderModern(this));

        enableEvents(java.awt.AWTEvent.FOCUS_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK | java.awt.AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    @Override
    public void setBorder(Border border) {
        if (!(getBorder() instanceof PasswordBoxBorderModern)) {
            super.setBorder(new PasswordBoxBorderModern(this));
        }
    }

    @Override
    public void updateUI() {
        setUI(new BasicPasswordFieldUI());
    }

    private Rectangle areaIkon() {
        return new Rectangle(getWidth() - LEBAR_IKON - 3, 0, LEBAR_IKON, getHeight());
    }

    @Override
    protected void processFocusEvent(FocusEvent e) {
        super.processFocusEvent(e);
        if (e.getID() == FocusEvent.FOCUS_GAINED || e.getID() == FocusEvent.FOCUS_LOST) {
            repaint();
        }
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
            hoverIkon = false;
            setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            repaint();
        } else if (id == MouseEvent.MOUSE_PRESSED) {
            if (ikonMata && isEnabled() && areaIkon().contains(e.getPoint())) {
                tampilkan = !tampilkan;
                setEchoChar(tampilkan ? (char) 0 : TITIK);
                e.consume();
                requestFocusInWindow();
                repaint();
            }
        }
    }

    @Override
    protected void processMouseMotionEvent(MouseEvent e) {
        super.processMouseMotionEvent(e);
        if (e.getID() == MouseEvent.MOUSE_MOVED) {
            boolean di = ikonMata && areaIkon().contains(e.getPoint());
            if (di != hoverIkon) {
                hoverIkon = di;
                setCursor(Cursor.getPredefinedCursor(di ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
                repaint();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (ikonMata && isEnabled()) {
            gambarMata((Graphics2D) g.create());
        }
    }

    private void gambarMata(Graphics2D g2) {
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Rectangle r = areaIkon();
            float cx = r.x + r.width / 2f;
            float cy = r.y + r.height / 2f;

            if (hoverIkon) {
                g2.setColor(new Color(22, 160, 93, 35));   
                g2.fill(new RoundRectangle2D.Float(cx - 9, cy - 7, 18, 14, 6, 6));
            }

            Color fg = getForeground();
            boolean latarGelap = (fg.getRed() + fg.getGreen() + fg.getBlue()) > 600;
            g2.setColor(hoverIkon || tampilkan ? (latarGelap ? AKSEN : IKON_AKTIF) : IKON);
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // bentuk mata
            Path2D mata = new Path2D.Float();
            mata.moveTo(cx - 6.5f, cy);
            mata.quadTo(cx, cy - 6.5f, cx + 6.5f, cy);
            mata.quadTo(cx, cy + 6.5f, cx - 6.5f, cy);
            g2.draw(mata);
            g2.fill(new Ellipse2D.Float(cx - 2f, cy - 2f, 4f, 4f));

            if (!tampilkan) {
                g2.draw(new Line2D.Float(cx - 6f, cy + 5f, cx + 6f, cy - 5f));
            }
        } finally {
            g2.dispose();
        }
    }

    public boolean isIkonMata() { return ikonMata; }
    public void setIkonMata(boolean b) {
        ikonMata = b;
        if (!b && tampilkan) {
            tampilkan = false;
            setEchoChar(TITIK);
        }
        revalidate();
        repaint();
    }
}