package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

/**
 * A potion that gives the player a temporary vision boost.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class VisionPotion extends Potion {
    private final int myDurationInTicks;
    private final double myVisionMultiplier;

    public VisionPotion(int theX, int theY, int theWidth, int theHeight, int theDurationInTicks, double theVisionMultiplier) {
        super(theX, theY, theWidth, theHeight,
                "Boosts player vision by " + theVisionMultiplier + " for " + theDurationInTicks + " ticks.");
        myDurationInTicks = theDurationInTicks;
        myVisionMultiplier = theVisionMultiplier;
    }

    @Override
    public void applyEffect(Player theTarget) {
        theTarget.setVisionBoost(true, myVisionMultiplier, myDurationInTicks);
    }
}