package drippyspelunk.controller.sprite;

import javax.swing.ImageIcon;

/**
 * Manages all sprite loadings for the application.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public final class SpriteManager {

    private static final String SPRITES_PATH = "/sprite/";
    private static final SpriteManager INSTANCE = new SpriteManager();

    private SpriteManager() {
    }

    public static synchronized void initialize() {
        new SpriteBuilder().setIdentifier("exampleSheet").setPath(SPRITES_PATH + "example.png").load();

        System.out.println("SpriteManager initialized with all sprites.");
    }

    public static SpriteManager getInstance() {
        return INSTANCE;
    }

    public static ImageIcon getSprite(final String theIdentifier) {
        final Sprite sprite = Sprite.getSprite(theIdentifier);
        if (sprite == null) {
            throw new IllegalArgumentException("Sprite not found " + theIdentifier);
        }
        return sprite.getImageIcon();
    }

    public static class SpriteBuilder {
        private String myIdentifier;
        private String myPath;

        public SpriteBuilder setIdentifier(final String theIdentifier) {
            myIdentifier = theIdentifier;
            return this;
        }

        public SpriteBuilder setPath(final String thePath) {
            myPath = thePath;
            return this;
        }

        public void load() {
            if (myIdentifier == null || myPath == null) {
                System.err.println("Failed to load sprite");
                return;
            }
            Sprite.preloadSprite(myIdentifier, myPath);
        }
    }
}