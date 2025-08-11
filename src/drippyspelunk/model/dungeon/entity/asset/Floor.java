package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon Floor Tiles
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class Floor extends GameObject {
    private final int myFloorType;
    private final String mySpriteIdentifier;

    public Floor(int theX, int theY, int theWidth, int theHeight, final int theFloorType, final int theBiome) {
        super(theX, theY, theWidth, theHeight);
        myFloorType = theFloorType;
        mySpriteIdentifier = getSpriteIdentifierFromFloorType(theBiome, theFloorType);
    }

    @Override
    public void update() {
    }

    public int getFloorType() {
        return myFloorType;
    }

    public String getSpriteIdentifier() {
        return mySpriteIdentifier;
    }

    private String getSpriteIdentifierFromFloorType(final int theBiome, final int theFloorType) {
        if (theFloorType > 0 && theFloorType <= 10) {
            return "floor_sprite_biome" + theBiome + "_" + (char) ('a' + theFloorType - 1);
        }
        return null;
    }
}