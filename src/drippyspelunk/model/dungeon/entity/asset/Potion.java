package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * Base class for all potions.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @author David Norman
 * @version 1.3
 */
public abstract class  Potion extends Consumable {
    protected String myEffectDescription;

    public Potion(int theX, int theY, int theWidth, int theHeight, String theEffectDescription) {
        super(theX, theY, theWidth, theHeight);
        myEffectDescription = theEffectDescription;
    }

    public String getEffectDescription() {
        return myEffectDescription;
    }

    public abstract void applyEffect(Player theTarget);

    @Override
    public void update() {

    }

    public String getName(){
        return "potion";
    }

}