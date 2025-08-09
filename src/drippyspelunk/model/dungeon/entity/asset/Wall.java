package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon wall tiles
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class Wall extends GameObject {
    private final int myWallType;
    private final String mySpriteIdentifier;

    public Wall(int theX, int theY, int theWidth, int theHeight, final int theWallType, final int theBiome) {
        super(theX, theY, theWidth, theHeight);
        myWallType = theWallType;
        mySpriteIdentifier = getSpriteIdentifierFromWallType(theBiome, theWallType);
    }

    @Override
    public void update() {
    }

    public int getWallType() {
        return myWallType;
    }

    public String getSpriteIdentifier() {
        return mySpriteIdentifier;
    }

    private String getSpriteIdentifierFromWallType(final int theBiome, final int theWallType) {
        if (theWallType >= 11 && theWallType <= 20) {
            char wallCharacter = (char) ('A' + (theWallType - 11));
            return "wall_sprite_biome" + theBiome + "_" + wallCharacter;
        }
        return null;
    }
}