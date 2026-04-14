/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Owner
 */
public class WarnaTableKamarInap extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (row % 2 == 1){
            component.setBackground(new Color(255,244,244));
            component.setForeground(new Color(50,50,50));
        }else{
            component.setBackground(new Color(255,255,255));
            component.setForeground(new Color(50,50,50));
        }
        // Cek nilai kolom ke-17
        Object kolom17 = table.getValueAt(row, 17);
        if (kolom17 != null) {
            try {
                int nilai = Integer.parseInt(kolom17.toString());
                if (nilai > 3) {
                    // Ubah warna jadi merah jika nilai > 3
                    component.setBackground(new Color(255, 51, 51)); // merah
                    component.setForeground(new Color(255, 255, 255)); // teks putih
                }
            } catch (NumberFormatException e) {
                e.printStackTrace(); // kalau isi kolom bukan angka
            }
        }

        return component;
    }
}
