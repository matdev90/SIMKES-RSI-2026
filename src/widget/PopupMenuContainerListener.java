package widget;

import java.awt.event.ContainerEvent;
import java.awt.event.ContainerListener;

public class PopupMenuContainerListener implements ContainerListener {
    @Override
    public void componentAdded(ContainerEvent e) {
        PopupMenu.tembuskan(e.getChild());
    }

    @Override
    public void componentRemoved(ContainerEvent e) {
        // No additional cleanup needed; popup owns its children lifecycle.
    }
}