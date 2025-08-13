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
    private final int myDurationInTicks;

    public PoisonPotion(int theX, int theY, int theWidth, int theHeight, int theDurationInTicks) {
        super(theX, theY, theWidth, theHeight, "Player is poisoned for " + theDurationInTicks/60 + " seconds.");
        myDurationInTicks = theDurationInTicks;
    }

    @Override
    public void applyEffect(Player theTarget) {
        theTarget.setPoisoned(true,myDurationInTicks);
    }

    @Override
    public String getName() {
        return "poison_potion";
    }
}