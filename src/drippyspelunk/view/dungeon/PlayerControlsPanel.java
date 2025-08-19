package drippyspelunk.view.dungeon;

import drippyspelunk.controller.sprite.SpriteManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Panel to display pillar objective tracking and animated controls based on game state.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.4
 */
public class PlayerControlsPanel extends JPanel implements PropertyChangeListener {

    private static final int SPRITE_WIDTH = 80;
    private static final int SPRITE_HEIGHT = 360;
    private static final int TOTAL_PILLARS = 4;

    // Text styling constants
    private static final int OBJECTIVE_FONT_SIZE = 8;
    private static final int PILLARS_FONT_SIZE = 9;
    private static final int TEXT_MARGIN = 5;
    private static final int LINE_SPACING = 12;
    private static final int TEXT_AREA_HEIGHT = 80; // Reserve space for text at top

    private final DungeonCrawlerLogic myLogic;
    private final int myGuiScale;

    private int myAnimationFrameIndex = 0;
    private int myPillarsCollected = 0;

    public PlayerControlsPanel(final int theWidth, final int theHeight, final DungeonCrawlerLogic theLogic, final int theGuiScale) {
        myLogic = theLogic;
        myGuiScale = theGuiScale;
        myPillarsCollected = TOTAL_PILLARS; // Start with 4 pillars to collect

        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.DARK_GRAY);

        // Listen for pillar collection events
        myLogic.addPropertyChangeListener(DungeonCrawlerLogic.PILLARS_COLLECTED_PROPERTY, this);
    }

    public void setAnimationFrame(final int theFrame) {
        myAnimationFrameIndex = theFrame;
    }

    public void setPillarsCollected(final int thePillarsRemaining) {
        myPillarsCollected = thePillarsRemaining;
    }

    @Override
    protected void paintComponent(final Graphics theGraphics) {
        super.paintComponent(theGraphics);
        final Graphics2D g2d = (Graphics2D) theGraphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Draw objective text at the top
        drawObjectiveText(g2d);

        // Draw controls sprite below the text
        drawControlsSprite(g2d);

        g2d.dispose();
    }

    private void drawObjectiveText(final Graphics2D theGraphics) {
        theGraphics.setColor(Color.WHITE);

        // Objective title
        final Font objectiveFont = new Font("SansSerif", Font.BOLD, OBJECTIVE_FONT_SIZE * myGuiScale);
        theGraphics.setFont(objectiveFont);
        final String objectiveText = "Objective:";
        final FontMetrics objectiveFm = theGraphics.getFontMetrics();
        final int objectiveX = (getWidth() - objectiveFm.stringWidth(objectiveText)) / 2;
        final int objectiveY = TEXT_MARGIN * myGuiScale + objectiveFm.getAscent();
        theGraphics.drawString(objectiveText, objectiveX, objectiveY);

        // Objective description - word wrapped
        final Font descFont = new Font("SansSerif", Font.PLAIN, (OBJECTIVE_FONT_SIZE - 1) * myGuiScale);
        theGraphics.setFont(descFont);
        theGraphics.setColor(Color.LIGHT_GRAY);

        final String[] descLines = {"Find all 4 pillars", "and escape!"};
        final FontMetrics descFm = theGraphics.getFontMetrics();
        int descY = objectiveY + (LINE_SPACING * myGuiScale);

        for (String line : descLines) {
            final int descX = (getWidth() - descFm.stringWidth(line)) / 2;
            theGraphics.drawString(line, descX, descY);
            descY += descFm.getHeight();
        }

        // Pillars found counter
        final Font pillarsFont = new Font("SansSerif", Font.BOLD, PILLARS_FONT_SIZE * myGuiScale);
        theGraphics.setFont(pillarsFont);
        final int pillarsFound = TOTAL_PILLARS - myPillarsCollected;
        final String pillarsText = "Pillars Found:" + pillarsFound + "/" + TOTAL_PILLARS;

        // Color based on progress
        if (pillarsFound == TOTAL_PILLARS) {
            theGraphics.setColor(Color.GREEN);
        } else if (pillarsFound > 0) {
            theGraphics.setColor(Color.YELLOW);
        } else {
            theGraphics.setColor(Color.WHITE);
        }

        final FontMetrics pillarsFm = theGraphics.getFontMetrics();
        final int pillarsX = (getWidth() - pillarsFm.stringWidth(pillarsText)) / 2;
        final int pillarsY = descY + (LINE_SPACING * myGuiScale);
        theGraphics.drawString(pillarsText, pillarsX, pillarsY);
    }

    private void drawControlsSprite(final Graphics2D theGraphics) {
        final String spriteIdentifier = myLogic.isInCombat()
                ? "controls_combat_" + myAnimationFrameIndex
                : "controls_normal_" + myAnimationFrameIndex;

        final ImageIcon spriteIcon = SpriteManager.getSprite(spriteIdentifier);

        if (spriteIcon != null) {
            final int scaledWidth = SPRITE_WIDTH * myGuiScale;
            final int scaledHeight = SPRITE_HEIGHT * myGuiScale;

            // Position controls below the text area
            final int controlsY = TEXT_AREA_HEIGHT * myGuiScale;
            theGraphics.drawImage(spriteIcon.getImage(), 0, controlsY, scaledWidth, scaledHeight, this);
        } else {
            // Fallback rectangle below text
            final int scaledWidth = SPRITE_WIDTH * myGuiScale;
            final int scaledHeight = SPRITE_HEIGHT * myGuiScale;
            final int controlsY = TEXT_AREA_HEIGHT * myGuiScale;

            theGraphics.setColor(Color.MAGENTA);
            theGraphics.fillRect(0, controlsY, scaledWidth, scaledHeight);
        }
    }

    @Override
    public void propertyChange(final PropertyChangeEvent theEvent) {
        if (DungeonCrawlerLogic.PILLARS_COLLECTED_PROPERTY.equals(theEvent.getPropertyName())) {
            myPillarsCollected = (Integer) theEvent.getNewValue();
        }
    }
}