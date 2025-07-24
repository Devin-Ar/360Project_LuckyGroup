package drippyspelunk.view;

import drippyspelunk.model.dungeon.*;
import drippyspelunk.model.dungeon.entity.*;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The view of the dungeon crawler. Just the game, no bars.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class DungeonCrawlerView extends JPanel implements PropertyChangeListener {

    // Define how much of the top/bottom is 'off-screen'.
    // This value is for visual effect only for the top/bottom walls/doors.
    private static final int WALL_OFFSCREEN_AMOUNT = 28;

    private final DungeonCrawlerLogic myModel;
    private final int myGuiScale;



    public DungeonCrawlerView(DungeonCrawlerLogic theLogic, int logicalWidth, int logicalHeight, int theGuiScale) {
        this.myModel = theLogic;
        this.myGuiScale = theGuiScale;
        this.myModel.addPropertyChangeListener(this);

        // Set preferred size to the exact logical game dimensions (from DungeonCrawlerLogic)
        setPreferredSize(new Dimension(logicalWidth * myGuiScale, logicalHeight * myGuiScale));
        setBackground(Color.DARK_GRAY);
        setDoubleBuffered(true);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                requestFocusInWindow(); // Request focus when the component becomes visible
            }
        });

    }

    public void render(long currentTime) {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        int globalYOffset = WALL_OFFSCREEN_AMOUNT * myGuiScale;

        List<GameObject> gameObjectsToDraw = myModel.getCurrentGameObjects();
        for (GameObject obj : gameObjectsToDraw) {
            int renderX = obj.getX() * myGuiScale;
            int renderY = obj.getY() * myGuiScale - globalYOffset;
            int renderWidth = obj.getWidth() * myGuiScale;
            int renderHeight = obj.getHeight() * myGuiScale;

            switch (obj) {
                case Wall wall -> {
                    g2d.setColor(Color.GRAY);
                    // No special off-screen logic here; the globalYOffset handles it.
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Door door -> {
                    g2d.setColor(Color.ORANGE);
                    // No special off-screen logic here; the globalYOffset handles it.
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Player player -> {
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Enemy enemy -> {
                    g2d.setColor(Color.RED);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case HealthPotion healthpotion -> {
                    g2d.setColor(Color.PINK);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Bomb bomb -> {
                    g2d.setColor(Color.GRAY);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case BreakableWall breakablewall -> {
                g2d.setColor(Color.ORANGE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Chest chest -> {
                    g2d.setColor(Color.BLUE);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                case Trap trap -> {
                    g2d.setColor(Color.BLACK);
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
                default -> {
                    g2d.setColor(Color.GREEN.darker());
                    g2d.fillRect(renderX, renderY, renderWidth, renderHeight);
                }
            }
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getPropertyName().equals(DungeonCrawlerLogic.CURRENT_ROOM_PROPERTY)) {
            repaint();
        }
    }
}