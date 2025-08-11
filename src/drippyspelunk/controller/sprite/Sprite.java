package drippyspelunk.controller.sprite;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 * A class to hold and manage a single sprite.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public final class Sprite {

    private static final Map<String, Sprite> mySprites = new ConcurrentHashMap<>();
    private final ImageIcon myImage;

    private Sprite(final String theFilepath) {
        try (InputStream inputStream = getClass().getResourceAsStream(theFilepath)) {
            if (inputStream == null) {
                throw new IOException("Resource not found " + theFilepath);
            }
            Image image = ImageIO.read(inputStream);
            if (image == null) {
                throw new IOException("Failed to read " + theFilepath);
            }
            myImage = new ImageIcon(image);

        } catch (IOException exception) {
            System.err.println("Error loading image " + theFilepath);
            throw new RuntimeException("Failed to initialize sprite  " + theFilepath, exception);
        }
    }

    private Sprite(final BufferedImage theImage) {
        if (theImage == null) {
            throw new IllegalArgumentException("BufferedImage cannot be null.");
        }
        myImage = new ImageIcon(theImage);
    }

    public ImageIcon getImageIcon() {
        return myImage;
    }

    public static synchronized void preloadSprite(final String theIdentifier, final String theFilepath) {
        try {
            final Sprite sprite = new Sprite(theFilepath);
            mySprites.put(theIdentifier, sprite);
        } catch (final RuntimeException exception) {
            exception.printStackTrace();
        }
    }

    public static synchronized void preloadSpriteFromImage(final String theIdentifier, final BufferedImage theImage) {
        try {
            final Sprite sprite = new Sprite(theImage);
            mySprites.put(theIdentifier, sprite);
        } catch (final RuntimeException exception) {
            exception.printStackTrace();
        }
    }

    public static Sprite getSprite(final String theIdentifier) {
        return mySprites.get(theIdentifier);
    }

    public static void cleanupSprites() {
        mySprites.clear();
    }
}