package widget;

import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import javax.swing.JComponent;

public class PopupMenuHierarchyListener implements HierarchyListener {
    @Override
    public void hierarchyChanged(HierarchyEvent e) {
        if ((e.getChangeFlags() & (HierarchyEvent.PARENT_CHANGED | HierarchyEvent.SHOWING_CHANGED)) != 0
                && e.getComponent() instanceof JComponent) {
            PopupMenu.aturJendela((JComponent) e.getComponent());
        }
    }
}