package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;

/**
 * Blank temp panel.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class PlayerInformationPanel extends JPanel {

    public PlayerInformationPanel(int theWidth, int theHeight) {

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.ORANGE.darker());

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}