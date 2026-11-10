package widget;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;

public class RunText3 {

    JWindow window = new JWindow();
    JLabel label = new JLabel("Slide Text Swing, Slide Text Swing, ..........");
    JPanel windowContents = new JPanel();

    public RunText3() {
        windowContents.add(label);
        window.add(windowContents);
        window.pack();
        window.setLocationRelativeTo(null);
        final int desiredWidth = window.getWidth();
        window.getContentPane().setLayout(null);
        window.setSize(0, window.getHeight());
        window.setVisible(true);
        Timer timer = new Timer(20, new RunText3ExpandListener(this, desiredWidth));
        timer.start();
    }

    public void mainKill() {
        Timer timer = new Timer(6000, new RunText3KillListener());
        timer.start();
    }

    public static void main(String args[]) {
        EventQueue.invokeLater(new RunText3Runnable());
    }
}

class RunText3ExpandListener implements ActionListener {
    private final RunText3 runText3;
    private final int desiredWidth;

    RunText3ExpandListener(RunText3 rt3, int desiredWidth) {
        this.runText3 = rt3;
        this.desiredWidth = desiredWidth;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int newWidth = Math.min(runText3.window.getWidth() + 1, desiredWidth);
        runText3.window.setSize(newWidth, runText3.window.getHeight());
        runText3.windowContents.setLocation(newWidth - desiredWidth, 0);
        if (newWidth >= desiredWidth) {
            ((Timer) e.getSource()).stop();
            runText3.label.setForeground(Color.red);
            runText3.mainKill();
        }
    }
}

class RunText3KillListener implements ActionListener {
    @Override
    public void actionPerformed(ActionEvent e) {
        System.exit(0);
    }
}

class RunText3Runnable implements Runnable {
    @Override
    public void run() {
        RunText3 windowTest = new RunText3();
    }
}