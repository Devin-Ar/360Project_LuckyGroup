package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Represents the exit of the dungeon.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class Exit extends GameObject {

    public Exit(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
    }

    @Override
    public void update() {
    }
}