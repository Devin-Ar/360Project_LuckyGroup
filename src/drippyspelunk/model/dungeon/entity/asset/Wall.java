package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon wall tiles
 *
 * @author Devin Arroyo
 * @version 1.2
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
        char wallCharacter;

        if (theWallType >= 11 && theWallType <= 36) {
            wallCharacter = (char) ('A' + (theWallType - 11));
        }
        else if (theWallType >= 37 && theWallType <= 42) {
            wallCharacter = (char) ('a' + (theWallType - 37));
        }
        else {
            return null;
        }

        return "wall_sprite_biome" + theBiome + "_" + wallCharacter;
    }
}