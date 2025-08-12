package drippyspelunk.view.gameover;

import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.GameEndingType;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * The view for the game over screen, which displays a single unique background image based on the ending type.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class GameOverView extends JPanel {

    private static final int FONT_SIZE_MULTIPLIER = 24;
    private static final int ERROR_TEXT_PADDING = 20;

    private final int myLogicalWidth;
    private final int myLogicalHeight;
    private final int myGuiScale;
    private Image myEndingImage;
    private final Map<GameEndingType, String> myImageIdentifiers;

    public GameOverView(final int theLogicalWidth, final int theLogicalHeight, final int theGuiScale, final GameEndingType theEndingType) {
        myLogicalWidth = theLogicalWidth;
        myLogicalHeight = theLogicalHeight;
        myGuiScale = theGuiScale;

        myImageIdentifiers = new HashMap<>();
        myImageIdentifiers.put(GameEndingType.WIN, "ending_win");
        myImageIdentifiers.put(GameEndingType.FAKE_WIN, "ending_fake_win");
        myImageIdentifiers.put(GameEndingType.BOMB, "ending_death_bomb");
        myImageIdentifiers.put(GameEndingType.TRAP, "ending_death_trap");
        myImageIdentifiers.put(GameEndingType.POISON, "ending_death_poison");
        myImageIdentifiers.put(GameEndingType.MYSTERY_POTION, "ending_death_mystery");
        myImageIdentifiers.put(GameEndingType.ENEMY, "ending_death_enemy");
        setPreferredSize(new Dimension(theLogicalWidth * theGuiScale, theLogicalHeight * theGuiScale));
        loadEndingImage(theEndingType);
    }

    private void loadEndingImage(final GameEndingType theEndingType) {
        final String identifier = myImageIdentifiers.get(theEndingType);
        if (identifier != null) {
            final ImageIcon spriteIcon = SpriteManager.getSprite(identifier);
            if (spriteIcon != null) {
                myEndingImage = spriteIcon.getImage();
            } else {
                System.err.println("Error loading image " + identifier);
                myEndingImage = null;
            }
        } else {
            myEndingImage = null;
            System.err.println("No image identifier defined for ending type " + theEndingType);
        }
    }

    public void render() {
        repaint();
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2 = (Graphics2D) theGraphics.create();

        if (myEndingImage != null) {
            final int scaledWidth = myLogicalWidth * myGuiScale;
            final int scaledHeight = myLogicalHeight * myGuiScale;
            g2.drawImage(myEndingImage, 0, 0, scaledWidth, scaledHeight, this);
        }

        g2.dispose();
    }
}