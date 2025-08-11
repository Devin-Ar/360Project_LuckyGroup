package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A potion that deals instant damage to the player.
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class PoisonPotion extends Potion {
    private final int myDamage;

    public PoisonPotion(int theX, int theY, int theWidth, int theHeight, int theDamage) {
        super(theX, theY, theWidth, theHeight, "Instantly damages the player for " + theDamage + " health.");
        myDamage = theDamage;
    }

    @Override
    public void applyEffect(Player target) {
        target.takeDamage(myDamage);
    }
}