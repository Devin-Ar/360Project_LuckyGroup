package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A potion that gives the player a temporary speed boost.
 *
 * @author Devin Arroyo
 * @version 1.0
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
    public void applyEffect(Player target) {
        target.setSpeedBoost(true, mySpeedMultiplier, myDurationInTicks);
    }
}