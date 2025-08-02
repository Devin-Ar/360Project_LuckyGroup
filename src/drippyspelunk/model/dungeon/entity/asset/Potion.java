package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * Base class for all potions.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public abstract class Potion extends GameObject {
    protected String myEffectDescription;

    public Potion(int theX, int theY, int theWidth, int theHeight, String theEffectDescription) {
        super(theX, theY, theWidth, theHeight);
        myEffectDescription = theEffectDescription;
    }

    public String getEffectDescription() {
        return myEffectDescription;
    }

    public abstract void applyEffect(Object target);

    @Override
    public void update() {

    }
}