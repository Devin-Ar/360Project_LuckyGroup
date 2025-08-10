package drippyspelunk.controller.sprite;

import javax.swing.ImageIcon;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Manages all sprite loadings for the application.
 *
 * @author Devin Arroyo
 * @version 1.3
 */
public final class SpriteManager {

    private static final String SPRITES_PATH = "/sprite/";
    private static final SpriteManager INSTANCE = new SpriteManager();

    private SpriteManager() {
    }

    public static synchronized void initialize() {
        new SpriteBuilder().setIdentifier("exampleSheet").setPath(SPRITES_PATH + "example.png").load();

        new SpriteBuilder().setIdentifier("floor_sprite_biome1").setPath(SPRITES_PATH + "floor_sprite_biome1.png").loadFromSheetWithCharacters(32, 32, 10, 'a');
        new SpriteBuilder().setIdentifier("floor_sprite_biome2").setPath(SPRITES_PATH + "floor_sprite_biome2.png").loadFromSheetWithCharacters(32, 32, 10, 'a');
        new SpriteBuilder().setIdentifier("floor_sprite_biome3").setPath(SPRITES_PATH + "floor_sprite_biome3.png").loadFromSheetWithCharacters(32, 32, 10, 'a');
        new SpriteBuilder().setIdentifier("floor_sprite_biome4").setPath(SPRITES_PATH + "floor_sprite_biome4.png").loadFromSheetWithCharacters(32, 32, 10, 'a');
        new SpriteBuilder().setIdentifier("floor_sprite_biome5").setPath(SPRITES_PATH + "floor_sprite_biome5.png").loadFromSheetWithCharacters(32, 32, 10, 'a');

        new SpriteBuilder().setIdentifier("wall_sprite_biome1").setPath(SPRITES_PATH + "wall_sprite_biome1.png").loadFromSheetWithCharacters(32, 32, 10, 'A');
        new SpriteBuilder().setIdentifier("wall_sprite_biome2").setPath(SPRITES_PATH + "wall_sprite_biome2.png").loadFromSheetWithCharacters(32, 32, 10, 'A');
        new SpriteBuilder().setIdentifier("wall_sprite_biome3").setPath(SPRITES_PATH + "wall_sprite_biome3.png").loadFromSheetWithCharacters(32, 32, 10, 'A');
        new SpriteBuilder().setIdentifier("wall_sprite_biome4").setPath(SPRITES_PATH + "wall_sprite_biome4.png").loadFromSheetWithCharacters(32, 32, 10, 'A');
        new SpriteBuilder().setIdentifier("wall_sprite_biome5").setPath(SPRITES_PATH + "wall_sprite_biome5.png").loadFromSheetWithCharacters(32, 32, 10, 'A');

        new SpriteBuilder().setIdentifier("player").setPath(SPRITES_PATH + "player_animated_spritesheet.png")
                .loadAnimatedSheet(32, 64, 5, 10,
                        "standing_north", "standing_east", "standing_south", "standing_west",
                        "walking_north", "walking_east", "walking_south", "walking_west",
                        "idle_1", "idle_2");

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

        public void loadFromSheetWithCharacters(final int theSpriteWidth, final int theSpriteHeight, final int theSpriteCount, final char theStartChar) {
            try (InputStream inputStream = getClass().getResourceAsStream(myPath)) {
                if (inputStream == null) {
                    throw new IOException("Resource not found " + myPath);
                }
                BufferedImage sheet = ImageIO.read(inputStream);

                for (int i = 0; i < theSpriteCount; i++) {
                    BufferedImage subImage = sheet.getSubimage(0, i * theSpriteHeight, theSpriteWidth, theSpriteHeight);
                    String spriteIdentifier = myIdentifier + "_" + (char) (theStartChar + i);
                    Sprite.preloadSpriteFromImage(spriteIdentifier, subImage);
                }
            } catch (IOException exception) {
                System.err.println("Error loading spritesheet " + myPath);
                throw new RuntimeException("Failed to initialize spritesheet " + myPath, exception);
            }
        }

        public void loadAnimatedSheet(final int theSpriteWidth, final int theSpriteHeight, final int theFrameCount, final int theStateCount, final String... theStateIdentifiers) {
            if (theStateIdentifiers.length != theStateCount) {
                throw new IllegalArgumentException("Number of state identifiers must match state count");
            }
            try (InputStream inputStream = getClass().getResourceAsStream(myPath)) {
                if (inputStream == null) {
                    throw new IOException("Resource not found " + myPath);
                }
                BufferedImage sheet = ImageIO.read(inputStream);

                for (int row = 0; row < theStateCount; row++) {
                    for (int col = 0; col < theFrameCount; col++) {
                        BufferedImage subImage = sheet.getSubimage(col * theSpriteWidth, row * theSpriteHeight, theSpriteWidth, theSpriteHeight);
                        String spriteIdentifier = myIdentifier + "_" + theStateIdentifiers[row] + "_" + col;
                        Sprite.preloadSpriteFromImage(spriteIdentifier, subImage);
                    }
                }
            } catch (IOException exception) {
                System.err.println("Error loading animated spritesheet " + myPath);
                throw new RuntimeException("Failed to initialize animated spritesheet " + myPath, exception);
            }
        }
    }
}