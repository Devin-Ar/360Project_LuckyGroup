package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * An example potion that uses the potion factory. Not fully implemented.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class HealthPotion extends Potion {
    private final int myHealAmount;

    public HealthPotion(int theX, int theY, int theWidth, int theHeight, int theHealAmount) {
        super(theX, theY, theWidth, theHeight, "Restores " + theHealAmount + " health.");
        myHealAmount = theHealAmount;
    }

    @Override
    public void applyEffect(Player target) {
        target.heal(myHealAmount);
    }
}