package drippyspelunk.view.gameover;

import javax.swing.*;
import java.awt.*;

/**
 * The view for the game over screen.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class GameOverView extends JPanel {

    private static final String FONT_NAME = "SansSerif";
    private static final int BASE_FONT_SIZE = 48;
    private static final String GAME_OVER_TEXT = "GAME OVER";

    private final int myLogicalWidth;
    private final int myLogicalHeight;
    private final int myGuiScale;

    public GameOverView(final int theLogicalWidth, final int theLogicalHeight, final int theGuiScale) {
        myLogicalWidth = theLogicalWidth;
        myLogicalHeight = theLogicalHeight;
        myGuiScale = theGuiScale;

        setPreferredSize(new Dimension(myLogicalWidth, myLogicalHeight));
        setBackground(Color.BLACK);
    }

    public void render() {
        this.repaint();
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2 = (Graphics2D) theGraphics;

        g2.setFont(new Font(FONT_NAME, Font.BOLD, BASE_FONT_SIZE * myGuiScale));
        g2.setColor(Color.WHITE);

        // Keeps the Game Over message centered.
        final FontMetrics fm = g2.getFontMetrics();
        final int textWidth = fm.stringWidth(GAME_OVER_TEXT);
        final int x = (myLogicalWidth - textWidth) / 2;
        final int y = (myLogicalHeight - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(GAME_OVER_TEXT, x, y);
    }
}