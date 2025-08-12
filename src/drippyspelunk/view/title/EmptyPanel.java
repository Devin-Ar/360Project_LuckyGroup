package drippyspelunk.view.title;

import drippyspelunk.controller.sprite.SpriteManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * A panel for the base.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.1
 */
public class EmptyPanel extends JPanel {

    private BufferedImage mySpriteSheet;
    private final int mySpriteWidth = 480;
    private final int mySpriteHeight = 360;
    private final int myRows = 3;
    private final int myCols = 3;
    private int myCurrentFrame = 0;
    private final int myUIScale;

    public EmptyPanel(int theUIScale) {
        myUIScale = theUIScale;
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
                this.mySpriteSheet = (BufferedImage) img;
            } else {
                this.mySpriteSheet = new BufferedImage(
                        img.getWidth(this),
                        img.getHeight(this),
                        BufferedImage.TYPE_INT_ARGB
                );
                Graphics2D g2d = this.mySpriteSheet.createGraphics();
                g2d.drawImage(img, 0, 0, null);
                g2d.dispose();
            }
        } else {
            System.err.println("Sprite sheet 'exampleSheet' not found in SpriteManager.");
        }
    }

    public void advanceFrame() {
        myCurrentFrame = (myCurrentFrame + 1) % (myRows * myCols);
        revalidate();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (mySpriteSheet == null) {
            return;
        }

        int row = myCurrentFrame / myCols;
        int col = myCurrentFrame % myCols;
        int x = col * mySpriteWidth;
        int y = row * mySpriteHeight;

        Image currentSprite = mySpriteSheet.getSubimage(x, y, mySpriteWidth, mySpriteHeight);

        int scaledWidth = mySpriteWidth * myUIScale;
        int scaledHeight = mySpriteHeight * myUIScale;

        g.drawImage(currentSprite, 0, 0, scaledWidth, scaledHeight, this);
    }
}