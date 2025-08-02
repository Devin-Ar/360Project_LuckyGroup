package drippyspelunk.model.dungeon.entity.asset;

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
    public void applyEffect(Object target) {
        // This potion will eventually do something, but as of making the player has not health system
    }
}