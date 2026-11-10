package widget;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class TanggalFocusListener extends FocusAdapter {
    private final Tanggal tanggal;

    public TanggalFocusListener(Tanggal t) {
        this.tanggal = t;
    }

    @Override
    public void focusGained(FocusEvent e) {
        tanggal.repaint();
    }

    @Override
    public void focusLost(FocusEvent e) {
        tanggal.repaint();
    }
}