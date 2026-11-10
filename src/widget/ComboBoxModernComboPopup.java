package widget;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicComboPopup;

public class ComboBoxModernComboPopup extends BasicComboPopup {

    private static final long serialVersionUID = 1L;

    public ComboBoxModernComboPopup(JComboBox combo) {
        super(combo);
    }

    @Override
    protected JScrollPane createScroller() {
        JScrollPane sp = super.createScroller();
        if (sp.getVerticalScrollBar() != null) {
            sp.getVerticalScrollBar().setUI(new ScrollPane.ModernScrollBarUI());
        }
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }
}