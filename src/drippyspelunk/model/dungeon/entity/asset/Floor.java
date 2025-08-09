package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Dungeon Floor Tiles
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class Floor extends GameObject {
    public Floor(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
    }

    @Override
    public void update() {
    }
}