package drippyspelunk.view.dungeon;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;

import javax.swing.*;
import java.awt.*;

/**
 * Player information panel that shows player stats and combat status.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class PlayerInformationPanel extends JPanel {

    private final DungeonCrawlerLogic myLogic;

    public PlayerInformationPanel(int theWidth, int theHeight) {
        this(theWidth, theHeight, null);
    }

    public PlayerInformationPanel(int theWidth, int theHeight, DungeonCrawlerLogic theLogic) {
        myLogic = theLogic;
        setPreferredSize(new Dimension(theWidth, theHeight));
        setBackground(Color.ORANGE.darker());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (myLogic == null) {
            return;
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));

        int y = 20;
        g.drawString("Player Info", 10, y);
        y += 20;

        if (myLogic.getPlayer() != null) {
            g.drawString("Health: " + myLogic.getPlayer().getHealth() + "/" +
                    myLogic.getPlayer().getMaxHealth(), 10, y);
            y += 15;
            g.drawString("X: " + myLogic.getPlayer().getX(), 10, y);
            y += 15;
            g.drawString("Y: " + myLogic.getPlayer().getY(), 10, y);
            y += 20;

            if (myLogic.isInCombat()) {
                g.setColor(Color.RED);
                g.drawString("IN COMBAT", 10, y);
                y += 15;
                if (myLogic.getCurrentCombatEnemy() != null) {
                    g.setColor(Color.WHITE);
                    g.drawString("vs " + myLogic.getCurrentCombatEnemy().getName(), 10, y);
                    y += 15;
                    g.drawString("Enemy HP: " + myLogic.getCurrentCombatEnemy().getHealth() + "/" +
                            myLogic.getCurrentCombatEnemy().getMaxHealth(), 10, y);
                }
            }
        }
    }
}