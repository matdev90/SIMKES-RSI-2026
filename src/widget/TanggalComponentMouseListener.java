package widget;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TanggalComponentMouseListener extends MouseAdapter {
    private final Tanggal tanggal;

    public TanggalComponentMouseListener(Tanggal t) {
        this.tanggal = t;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        tanggal.setHover(true);
        tanggal.repaint();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        tanggal.setHover(false);
        tanggal.repaint();
    }
}