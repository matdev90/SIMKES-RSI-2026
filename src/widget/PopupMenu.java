package widget;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsDevice;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ContainerEvent;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JSeparator;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicPopupMenuUI;

public class PopupMenu extends JPopupMenu {
    private static final long serialVersionUID = 1L;
    static final int TEMBUS = 228;
    static final Color LATAR = new Color(255, 255, 254, TEMBUS);
    static final Color LATAR_PEJAL = new Color(255, 255, 254);
    static final Color GARIS = new Color(22, 160, 93, 40);
    static final int ARC = 18;
    private static final String KUNCI = "widget.PopupMenu.gaya";
    static final String KOTAK = "widget.PopupMenu.kotak";
    static final Color PEMISAH = new Color(228, 239, 232);

    private static final PopupMenuBorder BORDER = new PopupMenuBorder();
    private static final PopupMenuPemisahUI UI_PEMISAH = new PopupMenuPemisahUI();
    private static final PopupMenuContainerListener PEMISAH_BARU = new PopupMenuContainerListener();
    private static final PopupMenuHierarchyListener PASANG = new PopupMenuHierarchyListener();

    public PopupMenu() {
        super();
    }

    public PopupMenu(String label) {
        super(label);
    }

    @Override
    public void setVisible(boolean b) {
        if (b && !diDesigner(null)) {
            gayakanBilaAman(this, getInvoker());
        }
        super.setVisible(b);
    }

    public static void gayakanBilaAman(JPopupMenu p, Component pemicu) {
        if (p == null || Boolean.TRUE.equals(p.getClientProperty(KUNCI))) {
            return;
        }
        if (diDesigner(pemicu) || diDesigner(p)) {
            return;
        }
        try {
            gayakan(p);
        } catch (RuntimeException e) {
        }
    }

    public static boolean diDesigner(Component c) {
        if (java.beans.Beans.isDesignTime()) {
            return true;
        }
        ClassLoader cl = PopupMenu.class.getClassLoader();
        String nl = cl == null ? "" : cl.getClass().getName();
        if (nl.contains("netbeans") || nl.contains("openide")) {
            return true;
        }
        for (int i = 0; c != null && i < 60; i++) {
            String n = c.getClass().getName();
            if (n.startsWith("org.netbeans.") || n.startsWith("org.openide.")) {
                return true;
            }
            c = (c instanceof JPopupMenu && ((JPopupMenu) c).getInvoker() != null)
                    ? ((JPopupMenu) c).getInvoker() : c.getParent();
        }
        return false;
    }

    private static void gayakan(JPopupMenu p) {
        p.putClientProperty(KUNCI, Boolean.TRUE);
        p.setUI(new BasicPopupMenuUI());
        p.setOpaque(false);
        p.setBackground(LATAR);
        p.setBorder(BORDER);
        p.addHierarchyListener(PASANG);
        p.addContainerListener(PEMISAH_BARU);
        for (Component k : p.getComponents()) {
            tembuskan(k);
        }
    }

    static void tembuskan(Component k) {
        if (k instanceof JSeparator) {
            ((JSeparator) k).setUI(UI_PEMISAH);
        } else if (k instanceof JMenuItem) {
            ((JMenuItem) k).setOpaque(false);
        }
    }

    static void aturJendela(JComponent p) {
        Window w = SwingUtilities.getWindowAncestor(p);
        boolean jendelaSendiri = w instanceof JWindow
                && p.getParent() == ((JWindow) w).getContentPane();
        if (!jendelaSendiri) {
            p.putClientProperty(KOTAK, null);
            return;
        }
        if (bisaTransparan(w)) {
            JWindow jw = (JWindow) w;
            if (jw.getBackground() == null || jw.getBackground().getAlpha() != 0) {
                jw.setBackground(new Color(0, 0, 0, 0));
            }
            Container isi = jw.getContentPane();
            if (isi instanceof JComponent) {
                ((JComponent) isi).setOpaque(false);
            }
            jw.getRootPane().setOpaque(false);
            jw.getRootPane().putClientProperty("Window.shadow", Boolean.FALSE);
            p.putClientProperty(KOTAK, null);
        } else {
            p.putClientProperty(KOTAK, Boolean.TRUE);
        }
    }

    private static boolean bisaTransparan(Window w) {
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("linux") || os.contains("bsd") || os.contains("sunos")) {
                return false;
            }
            GraphicsDevice gd = w.getGraphicsConfiguration().getDevice();
            return gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
