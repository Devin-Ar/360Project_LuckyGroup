package drippyspelunk.view.dungeon;

import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;

/**
 * Panel to display controls and animated images based on game state.
 *
 * @author Devin Arroyo
 * @version 1.2
 */
public class PlayerControlsPanel extends JPanel {

    private static final int SPRITE_WIDTH = 80;
    private static final int SPRITE_HEIGHT = 360;

    private final DungeonCrawlerLogic myLogic;
    private final int myGuiScale;

    private int myAnimationFrameIndex = 0;

    public PlayerControlsPanel(final int theWidth, final int theHeight, final DungeonCrawlerLogic theLogic, final int theGuiScale) {
        myLogic = theLogic;
        myGuiScale = theGuiScale;

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.DARK_GRAY);
    }

    public void setAnimationFrame(final int theFrame) {
        myAnimationFrameIndex = theFrame;
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        final String spriteIdentifier = myLogic.isInCombat()
                ? "controls_combat_" + myAnimationFrameIndex
                : "controls_normal_" + myAnimationFrameIndex;

        final ImageIcon spriteIcon = SpriteManager.getSprite(spriteIdentifier);

        if (spriteIcon != null) {
            final int scaledWidth = SPRITE_WIDTH * myGuiScale;
            final int scaledHeight = SPRITE_HEIGHT * myGuiScale;
            g2d.drawImage(spriteIcon.getImage(), 0, 0, scaledWidth, scaledHeight, this);
        } else {
            g2d.setColor(Color.MAGENTA);
            g2d.fillRect(0, 0, SPRITE_WIDTH * myGuiScale, SPRITE_HEIGHT * myGuiScale);
        }

        g2d.dispose();
    }
}