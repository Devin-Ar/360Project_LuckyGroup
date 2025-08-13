package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A potion that gives the player a temporary speed boost.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Mark Malyshev
 * @version 1.2
 */
public class SpeedPotion extends Potion {
    private final int myDurationInTicks;
    private final double mySpeedMultiplier;

    public SpeedPotion(int theX, int theY, int theWidth, int theHeight, int theDurationInTicks, double theSpeedMultiplier) {
        super(theX, theY, theWidth, theHeight,
                "Boosts player speed by " + theSpeedMultiplier + " for " + theDurationInTicks + " ticks.");
        myDurationInTicks = theDurationInTicks;
        mySpeedMultiplier = theSpeedMultiplier;
    }

    @Override
    public void applyEffect(Player theTarget) {
        theTarget.setSpeedBoost(true, mySpeedMultiplier, myDurationInTicks);
    }

    public String getName() {
        return "speed_potion";
    }

}