package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Base class for all Consumables.
 *
 * @author Mark Malyshev
 * @version 1.0
 */
public abstract class Consumable extends GameObject {

    public Consumable(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);

    }

    @Override
    public void update() {

    }
}