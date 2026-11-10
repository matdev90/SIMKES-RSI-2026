package widget;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Component;
import java.awt.Dimension;

public class ComboBoxRendererItem extends DefaultListCellRenderer {

    private static final long serialVersionUID = 1L;

    @Override
    public Component getListCellRendererComponent(JList list, Object value, int index,
                                                  boolean isSelected, boolean cellHasFocus) {
        super.getListCellRendererComponent(list, value, index, isSelected, false);
        setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        if (index >= 0) {
            setOpaque(true);
            setBackground(isSelected ? ComboBox.PILIH_BG : java.awt.Color.WHITE);
            setForeground(isSelected ? ComboBox.PILIH_FG : ComboBox.TEKS);
        }
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = Math.max(d.height, 22);
        return d;
    }
}