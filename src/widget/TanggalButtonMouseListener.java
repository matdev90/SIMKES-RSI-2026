package widget;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractButton;

public class TanggalButtonMouseListener extends MouseAdapter {
    private final Tanggal tanggal;
    private final AbstractButton button;

    public TanggalButtonMouseListener(Tanggal t, AbstractButton b) {
        this.tanggal = t;
        this.button = b;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        tanggal.setHoverPanah(true);
        tanggal.repaint();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        tanggal.setHoverPanah(false);
        tanggal.repaint();
    }
}