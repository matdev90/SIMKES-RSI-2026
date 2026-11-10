package widget;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.ComboPopup;

public class ComboBoxModernUI extends BasicComboBoxUI {

    @Override
    protected JButton createArrowButton() {
        JButton b = new ComboBoxTombolPanah();
        b.setName("ComboBox.arrowButton");
        return b;
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
    }

    @Override
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        ListCellRenderer r = comboBox.getRenderer();
        Component c = r.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
        c.setFont(comboBox.getFont());
        c.setForeground(comboBox.isEnabled() ? comboBox.getForeground() : ComboBox.TEKS_OFF);
        c.setBackground(comboBox.getBackground());
        if (c instanceof JComponent) {
            ((JComponent) c).setOpaque(false);
        }
        currentValuePane.paintComponent(g, c, comboBox,
                bounds.x, bounds.y, bounds.width, bounds.height, c instanceof JComponent);
    }

    @Override
    protected ComboPopup createPopup() {
        return new ComboBoxModernComboPopup(comboBox);
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        padding = new Insets(0, 0, 0, 0);
    }

    @Override
    protected javax.swing.ComboBoxEditor createEditor() {
        BasicComboBoxEditor.UIResource ed = new BasicComboBoxEditor.UIResource();
        JComponent tf = (JComponent) ed.getEditorComponent();
        tf.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 2));
        tf.setOpaque(false);
        return ed;
    }
}