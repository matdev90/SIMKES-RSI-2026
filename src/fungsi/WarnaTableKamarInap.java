package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableKamarInap extends DefaultTableCellRenderer {

    // Kolom 17 = lama inap, kolom 6 = png_jawab (penjamin)
    private static final int KOLOM_LAMA   = 17;
    private static final int KOLOM_PENJAMIN = 6;

    // Warna zebra default
    private static final Color BG_GANJIL  = new Color(255, 244, 244);
    private static final Color BG_GENAP   = new Color(255, 255, 255);
    private static final Color FG_DEFAULT = new Color(50, 50, 50);

    // Warna peringatan BPJS
    private static final Color BG_MENDEKATI = new Color(255, 200, 80);   // oranye — hari ke-2
    private static final Color FG_MENDEKATI = new Color(90, 50, 0);      // teks gelap pada oranye

    private static final Color BG_MELEWATI  = new Color(220, 50, 50);    // merah — hari ke-3+
    private static final Color FG_MELEWATI  = new Color(255, 255, 255);  // teks putih pada merah

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component component = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        // 1. Warna zebra default
        if (row % 2 == 1) {
            component.setBackground(BG_GANJIL);
        } else {
            component.setBackground(BG_GENAP);
        }
        component.setForeground(FG_DEFAULT);

        // 2. Cek apakah penjamin adalah BPJS
        boolean isBpjs = false;
        if (table.getColumnCount() > KOLOM_PENJAMIN) {
            Object penjamin = table.getValueAt(row, KOLOM_PENJAMIN);
            if (penjamin != null) {
                isBpjs = "BPJS".equalsIgnoreCase(penjamin.toString().trim());
            }
        }

        // 3. Warnai berdasarkan lama inap — hanya untuk BPJS
        if (isBpjs && table.getColumnCount() > KOLOM_LAMA) {
            Object kolom17 = table.getValueAt(row, KOLOM_LAMA);
            if (kolom17 != null && !kolom17.toString().isEmpty()) {
                try {
                    int lama = Integer.parseInt(kolom17.toString().trim());
                    if (lama == 2) {
                        component.setBackground(BG_MENDEKATI);
                        component.setForeground(FG_MENDEKATI);
                    } else if (lama >= 3) {
                        component.setBackground(BG_MELEWATI);
                        component.setForeground(FG_MELEWATI);
                    }
                } catch (NumberFormatException e) {
                    // kolom bukan angka, abaikan
                }
            }
        }

        // 4. Override warna saat baris dipilih agar tetap terbaca
        if (isSelected) {
            component.setBackground(component.getBackground().darker());
        }

        return component;
    }
}