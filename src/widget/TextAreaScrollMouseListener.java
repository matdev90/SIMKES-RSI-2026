package widget;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TextAreaScrollMouseListener extends MouseAdapter {
    private final TextArea textArea;

    public TextAreaScrollMouseListener(TextArea ta) {
        this.textArea = ta;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        textArea.hover = true;
        textArea.repaintBungkus();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        textArea.hover = false;
        textArea.repaintBungkus();
    }
}