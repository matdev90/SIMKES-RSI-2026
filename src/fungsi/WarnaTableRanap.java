package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableRanap extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        
        // 1. Warna dasar ganjil/genap
        if (row % 2 == 1){
            component.setBackground(new Color(255,244,244));
            component.setForeground(new Color(50,50,50));
        } else {
            component.setBackground(new Color(255,255,255));
            component.setForeground(new Color(50,50,50));
        }

        // 2. Cek kolom 20 dengan penanganan null yang AMAN
        Object valKol20 = table.getValueAt(row, 20);
        if (valKol20 != null && "Sudah".equals(valKol20.toString())){
            component.setBackground(new Color(0,153,51));
            component.setForeground(new Color(255,230,230));        
        }

        // 3. PENTING: Kembalikan warna seleksi bawaan Swing jika baris sedang diklik
        if (isSelected) {
            component.setBackground(table.getSelectionBackground());
            component.setForeground(table.getSelectionForeground());
        }

        return component;
    }
}
