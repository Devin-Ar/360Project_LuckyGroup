package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;

/**
 * Blank temp panel.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class PlayerControlsPanel extends JPanel {

    public PlayerControlsPanel(int theWidth, int theHeight) {

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.GRAY.darker());

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}