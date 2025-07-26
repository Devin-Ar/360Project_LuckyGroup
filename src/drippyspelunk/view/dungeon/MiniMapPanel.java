package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;

/**
 * Blank temp panel.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class MiniMapPanel extends JPanel {

    public MiniMapPanel(int theWidth, int theHeight) {

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.PINK.darker());

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}