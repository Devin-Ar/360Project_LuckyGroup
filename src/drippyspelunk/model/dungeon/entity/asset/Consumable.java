package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * Base class for all Consumables.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.2
 */
public abstract class Consumable extends GameObject {

    public Consumable(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);

    }

    @Override
    public void update() {

    }

    public abstract String getName();

    public abstract void applyEffect(final Player thePlayer);
}