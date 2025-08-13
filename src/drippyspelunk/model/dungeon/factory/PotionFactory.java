package drippyspelunk.model.dungeon.factory;

import drippyspelunk.model.dungeon.entity.asset.HealthPotion;
import drippyspelunk.model.dungeon.entity.asset.MysteryPotion;
import drippyspelunk.model.dungeon.entity.asset.PoisonPotion;
import drippyspelunk.model.dungeon.entity.asset.Potion;
import drippyspelunk.model.dungeon.entity.asset.SpeedPotion;
import drippyspelunk.model.dungeon.entity.asset.VisionPotion;

import java.util.Random;

/**
 * A factory class for creating various Potion instances.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.3
 */
public class PotionFactory {

    public static final String TYPE_HEALING = "healing";
    public static final String TYPE_POISON = "poison";
    public static final String TYPE_SPEED = "speed";
    public static final String TYPE_VISION = "vision";
    public static final String TYPE_MYSTERY = "mystery";

    private static final Random myRandom = new Random();

    public static Potion createPotion(
            String theType,
            int theX,
            int theY,
            int theWidth,
            int theHeight,
            Object... theAdditionalParams) {

        return switch (theType.toLowerCase()) {
            case TYPE_HEALING -> {
                if (theAdditionalParams.length == 1 && theAdditionalParams[0] instanceof Integer) {
                    yield new HealthPotion(theX, theY, theWidth, theHeight, (int) theAdditionalParams[0]);
                } else {
                    throw new IllegalArgumentException("Health Potion Spawn Failed, invalid parameters.");
                }
            }
            case TYPE_POISON -> {
                if (theAdditionalParams.length == 1 &&
                        theAdditionalParams[0] instanceof Integer)
                        {
                            yield new PoisonPotion(theX, theY, theWidth, theHeight,  (int) theAdditionalParams[0]);
                } else {
                    throw new IllegalArgumentException("Poison Potion Spawn Failed, invalid parameters.");
                }
            }
            case TYPE_SPEED -> {
                if (theAdditionalParams.length == 2 &&
                        theAdditionalParams[0] instanceof Integer &&
                        theAdditionalParams[1] instanceof Double) {
                    yield new SpeedPotion(theX, theY, theWidth, theHeight, (int) theAdditionalParams[0], (double) theAdditionalParams[1]);
                } else {
                    throw new IllegalArgumentException("Speed Potion Spawn Failed, invalid parameters.");
                }
            }
            case TYPE_VISION -> {
                if (theAdditionalParams.length == 2 &&
                        theAdditionalParams[0] instanceof Integer &&
                        theAdditionalParams[1] instanceof Double) {
                    yield new VisionPotion(theX, theY, theWidth, theHeight, (int) theAdditionalParams[0], (double) theAdditionalParams[1]);
                } else {
                    throw new IllegalArgumentException("Vision Potion Spawn Failed, invalid parameters.");
                }
            }
            case TYPE_MYSTERY -> new MysteryPotion(theX, theY, theWidth, theHeight);

            default -> throw new IllegalArgumentException("Unknown Potion type: " + theType);
        };
    }

    public static Potion createRandomPotion(int theX, int theY, int theWidth, int theHeight) {
        int potionType = myRandom.nextInt(5);

        return switch (potionType) {
            case 0 -> createPotion(TYPE_HEALING, theX, theY, theWidth, theHeight, 50);
            case 1 -> createPotion(TYPE_POISON, theX, theY, theWidth, theHeight, myRandom.nextInt(110,600) + 1);
            case 2 -> createPotion(TYPE_SPEED, theX, theY, theWidth, theHeight, 600, 1.5);
            case 3 -> createPotion(TYPE_VISION, theX, theY, theWidth, theHeight, 600, 1.5);
            case 4 -> createPotion(TYPE_MYSTERY, theX, theY, theWidth, theHeight);
            default -> null;
        };
    }
}