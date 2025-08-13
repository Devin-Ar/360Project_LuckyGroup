package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * An example potion that uses the potion factory. Not fully implemented.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Mark Malyshev
 * @version 1.3
 */
public class HealthPotion extends Potion {
    private final int myHealAmount;

    public HealthPotion(int theX, int theY, int theWidth, int theHeight, int theHealAmount) {
        super(theX, theY, theWidth, theHeight, "Restores " + theHealAmount + " health.");
        myHealAmount = theHealAmount;
    }

    @Override
    public void applyEffect(Player theTarget) {
        theTarget.heal(myHealAmount);
    }

    @Override
    public String getName(){
        return "health_potion";
    }
}