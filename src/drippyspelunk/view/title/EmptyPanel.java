package drippyspelunk.view.title;

import drippyspelunk.controller.sprite.SpriteManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A panel for the base.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class EmptyPanel extends JPanel {

    private BufferedImage spriteSheet;
    private final int spriteWidth = 480;
    private final int spriteHeight = 360;
    private final int rows = 3;
    private final int cols = 3;
    private int currentFrame = 0;
    private final int uiScale;

    public EmptyPanel(int uiScale) {
        this.uiScale = uiScale;
        setOpaque(true);
        setBackground(Color.BLACK);
        setFocusable(true);
        loadSpriteSheet();

        final int delay = 100;
        new Timer(delay, event -> advanceFrame()).start();
    }

    private void loadSpriteSheet() {
        ImageIcon spriteIcon = SpriteManager.getSprite("exampleSheet");
        if (spriteIcon != null) {
            Image img = spriteIcon.getImage();
            if (img instanceof BufferedImage) {
                this.spriteSheet = (BufferedImage) img;
            } else {
                this.spriteSheet = new BufferedImage(
                        img.getWidth(this),
                        img.getHeight(this),
                        BufferedImage.TYPE_INT_ARGB
                );
                Graphics2D g2d = this.spriteSheet.createGraphics();
                g2d.drawImage(img, 0, 0, null);
                g2d.dispose();
            }
        } else {
            System.err.println("Sprite sheet 'exampleSheet' not found in SpriteManager.");
        }
    }

    public void advanceFrame() {
        currentFrame = (currentFrame + 1) % (rows * cols);
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (spriteSheet == null) {
            return;
        }

        int row = currentFrame / cols;
        int col = currentFrame % cols;
        int x = col * spriteWidth;
        int y = row * spriteHeight;

        Image currentSprite = spriteSheet.getSubimage(x, y, spriteWidth, spriteHeight);

        int scaledWidth = spriteWidth * uiScale;
        int scaledHeight = spriteHeight * uiScale;

        g.drawImage(currentSprite, 0, 0, scaledWidth, scaledHeight, this);
    }
}