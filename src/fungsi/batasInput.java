/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package fungsi;

import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

/**
 * batasInput - versi self-contained TANPA anonymous class.
 * Hasil compile: HANYA fungsi/batasInput.class (tidak ada batasInput$1, $2, $3, $4)
 *
 * Perubahan dari versi original:
 * - 4 anonymous PlainDocument -> 4 static nested class
 *
 * @author Owner
 */
public class batasInput {
    private final int length;

    public batasInput(int length){this.length=length;}

    public PlainDocument getFilter(JTextField inputan){
        return new FilterDocument(inputan, length);
    }

    public PlainDocument getFilter(JTextArea inputan){
        return new FilterAreaDocument(inputan, length);
    }

    public PlainDocument getOnlyAngka(JTextField inputan) {
        return new AngkaDocument(inputan, length);
    }

    public PlainDocument getKata(JTextField inputan){
        return new KataDocument(inputan, length);
    }

    public PlainDocument getKata(JTextArea inputan){
        return new KataAreaDocument(inputan, length);
    }

    /**
     * Filter umum untuk JTextField (huruf, angka, spasi, uppercase)
     */
    private static class FilterDocument extends PlainDocument {
        private final int maxLength;
        private final JTextField component;

        FilterDocument(JTextField inputan, int maxLen) {
            this.component = inputan;
            this.maxLength = maxLen;
        }

        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            if (str == null) return;
            
            StringBuilder buf = new StringBuilder();
            int c = 0;
            char[] upp = str.toCharArray();
            for (int i = 0; i < upp.length; i++) {
                upp[i] = Character.toUpperCase(upp[i]);
                boolean isOnlyAngka = Character.isDigit(upp[i]);
                boolean isOnlyLetter = Character.isLetter(upp[i]);
                boolean isOnlySpasi = Character.isSpaceChar(upp[i]);
                // Perilaku resmi SIMRS Khanza: huruf, angka, spasi, DAN simbol
                // lain semuanya lolos (cabang else-if isOnlyLetter==false di upstream).
                if (isOnlyLetter || isOnlyAngka || isOnlySpasi || !isOnlyLetter) {
                    upp[c++] = upp[i];
                }
            }
            buf.append(upp, 0, c);
            
            int x = component.getText().length();
            if (x < maxLength) {
                super.insertString(offs, new String(buf).replaceAll("'", "").replaceAll("\\\\", ""), a);
            }
        }
    }

    /**
     * Filter untuk JTextArea (huruf, angka, spasi, uppercase)
     */
    private static class FilterAreaDocument extends PlainDocument {
        private final int maxLength;
        private final JTextArea component;

        FilterAreaDocument(JTextArea inputan, int maxLen) {
            this.component = inputan;
            this.maxLength = maxLen;
        }

        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            if (str == null) return;
            
            StringBuilder buf = new StringBuilder();
            int c = 0;
            char[] upp = str.toCharArray();
            for (int i = 0; i < upp.length; i++) {
                upp[i] = Character.toUpperCase(upp[i]);
                boolean isOnlyAngka = Character.isDigit(upp[i]);
                boolean isOnlyLetter = Character.isLetter(upp[i]);
                boolean isOnlySpasi = Character.isSpaceChar(upp[i]);
                // Perilaku resmi SIMRS Khanza: huruf, angka, spasi, DAN simbol
                // lain semuanya lolos (cabang else-if isOnlyLetter==false di upstream).
                if (isOnlyLetter || isOnlyAngka || isOnlySpasi || !isOnlyLetter) {
                    upp[c++] = upp[i];
                }
            }
            buf.append(upp, 0, c);
            
            int x = component.getText().length();
            if (x < maxLength) {
                super.insertString(offs, new String(buf).replaceAll("'", "").replaceAll("\\\\", ""), a);
            }
        }
    }

    /**
     * Filter hanya angka (dan titik, strip) untuk JTextField
     */
    private static class AngkaDocument extends PlainDocument {
        private final int maxLength;
        private final JTextField component;

        AngkaDocument(JTextField inputan, int maxLen) {
            this.component = inputan;
            this.maxLength = maxLen;
        }

        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            if (str == null) return;
            
            StringBuilder buf = new StringBuilder();
            int c = 0;
            char[] upp = str.toCharArray();
            for (int i = 0; i < upp.length; i++) {
                upp[i] = Character.toUpperCase(upp[i]);
                boolean isOnlyAngka = Character.isDigit(upp[i]);
                boolean isOnlyTitik = upp[i] == '.';
                boolean isOnlyStrip = upp[i] == '-';
                if (isOnlyAngka || isOnlyTitik || isOnlyStrip) {
                    upp[c++] = upp[i];
                }
            }
            buf.append(upp, 0, c);
            
            int x = component.getText().length();
            if (x < maxLength) {
                super.insertString(offs, new String(buf), a);
            }
        }
    }

    /**
     * Filter kata (huruf, angka, spasi) untuk JTextField - tanpa uppercase
     */
    private static class KataDocument extends PlainDocument {
        private final int maxLength;
        private final JTextField component;

        KataDocument(JTextField inputan, int maxLen) {
            this.component = inputan;
            this.maxLength = maxLen;
        }

        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            if (str == null) return;
            
            StringBuilder buf = new StringBuilder();
            int c = 0;
            char[] upp = str.toCharArray();
            for (int i = 0; i < upp.length; i++) {
                boolean isOnlyAngka = Character.isDigit(upp[i]);
                boolean isOnlyLetter = Character.isLetter(upp[i]);
                boolean isOnlySpasi = Character.isSpaceChar(upp[i]);
                // Perilaku resmi SIMRS Khanza: huruf, angka, spasi, DAN simbol
                // lain semuanya lolos (cabang else-if isOnlyLetter==false di upstream).
                if (isOnlyLetter || isOnlyAngka || isOnlySpasi || !isOnlyLetter) {
                    upp[c++] = upp[i];
                }
            }
            buf.append(upp, 0, c);
            
            int x = component.getText().length();
            if (x < maxLength) {
                super.insertString(offs, new String(buf).replaceAll("'", "").replaceAll("\\\\", ""), a);
            }
        }
    }

    /**
     * Filter kata (huruf, angka, spasi) untuk JTextArea - tanpa uppercase
     */
    private static class KataAreaDocument extends PlainDocument {
        private final int maxLength;
        private final JTextArea component;

        KataAreaDocument(JTextArea inputan, int maxLen) {
            this.component = inputan;
            this.maxLength = maxLen;
        }

        @Override
        public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
            if (str == null) return;
            
            StringBuilder buf = new StringBuilder();
            int c = 0;
            char[] upp = str.toCharArray();
            for (int i = 0; i < upp.length; i++) {
                boolean isOnlyAngka = Character.isDigit(upp[i]);
                boolean isOnlyLetter = Character.isLetter(upp[i]);
                boolean isOnlySpasi = Character.isSpaceChar(upp[i]);
                // Perilaku resmi SIMRS Khanza: huruf, angka, spasi, DAN simbol
                // lain semuanya lolos (cabang else-if isOnlyLetter==false di upstream).
                if (isOnlyLetter || isOnlyAngka || isOnlySpasi || !isOnlyLetter) {
                    upp[c++] = upp[i];
                }
            }
            buf.append(upp, 0, c);
            
            int x = component.getText().length();
            if (x < maxLength) {
                super.insertString(offs, new String(buf).replaceAll("'", "").replaceAll("\\\\", ""), a);
            }
        }
    }
    /**
 * Mempertahankan teks dan simbol URL tanpa mengubah kapitalisasi.
 * Input melebihi batas ditolak, bukan dipotong.
 */
public PlainDocument getTeksBebas(final JTextField inputan) {
    PlainDocument document = new PlainDocument();
    document.setDocumentFilter(new TeksBebasFilter(length));
    return document;
}

private static final class TeksBebasFilter
        extends javax.swing.text.DocumentFilter {

    private final int maxLength;

    TeksBebasFilter(int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException(
                "Batas panjang tidak boleh negatif"
            );
        }

        this.maxLength = maxLength;
    }

    @Override
    public void insertString(
            FilterBypass fb,
            int offset,
            String text,
            AttributeSet attrs
    ) throws BadLocationException {

        if (text == null || text.isEmpty()) {
            return;
        }

        replace(fb, offset, 0, text, attrs);
    }

    @Override
    public void replace(
            FilterBypass fb,
            int offset,
            int removedLength,
            String text,
            AttributeSet attrs
    ) throws BadLocationException {

        String pengganti = text == null ? "" : text;

        long panjangBaru = (long) fb.getDocument().getLength()
                - removedLength
                + pengganti.length();

        if (panjangBaru > maxLength) {
            throw new BadLocationException(
                "Panjang teks melebihi batas " + maxLength,
                offset
            );
        }

        fb.replace(offset, removedLength, pengganti, attrs);
    }
  }
}