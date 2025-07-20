package drippyspelunk.view;

import javax.swing.*;
import java.awt.*;

/**
 * Blank temp panel.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class ControlsPanel extends JPanel {

    public ControlsPanel(int theWidth, int theHeight) {

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.DARK_GRAY.darker());

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}