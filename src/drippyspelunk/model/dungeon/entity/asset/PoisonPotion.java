package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A potion that deals instant damage to the player.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Mark Malyshev
 * @version 1.3
 */
public class PoisonPotion extends Potion {
    private final int myDamage;

    public PoisonPotion(int theX, int theY, int theWidth, int theHeight, int theDamage) {
        super(theX, theY, theWidth, theHeight, "Instantly damages the player for " + theDamage + " health.");
        myDamage = theDamage;
    }

    @Override
    public void applyEffect(Player theTarget) {
        theTarget.takeDamage(myDamage);
    }

    @Override
    public String getName() {
        return "poison_potion";
    }
}