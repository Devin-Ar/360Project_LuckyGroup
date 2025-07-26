package drippyspelunk.view.dungeon;

import javax.swing.*;
import java.awt.*;

/**
 * A semi-transparent overlay panel with a gradient background and game title,
 * designed to be displayed on top of other layers in a JLayeredPane for the Dungeon Crawler.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class DungeonOverlayPanel extends JPanel { // Class name changed

    private final int myLogicalWidth;
    private final int myLogicalHeight;
    private final int myGuiScale;
    private final String myGameTitle;

    public DungeonOverlayPanel(int theLogicalWidth, int theLogicalHeight, int theGuiScale, String theGameTitle) {
        myLogicalWidth = theLogicalWidth;
        myLogicalHeight = theLogicalHeight;
        myGuiScale = theGuiScale;
        myGameTitle = theGameTitle;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();

        int panelWidth = myLogicalWidth;
        int panelHeight = myLogicalHeight;

        // 1. Draw the Gradient Background
        Color startColor = new Color(0, 0, 0, 150);
        Color endColor = new Color(50, 50, 50, 150);
        GradientPaint gradientPaint = new GradientPaint(0, 0, startColor, 0, panelHeight, endColor);
        g2d.setPaint(gradientPaint);
        g2d.fillRect(0, 0, panelWidth, panelHeight);

        // 2. Draw the Game Title Text
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 48 * myGuiScale / 2));

        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(myGameTitle);
        int textHeight = fm.getHeight();

        int textX = (panelWidth - textWidth) / 2;
        int textY = (panelHeight - textHeight) / 2 + fm.getAscent();

        g2d.drawString(myGameTitle, textX, textY);

        g2d.dispose();
    }
}