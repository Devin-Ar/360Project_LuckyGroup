package drippyspelunk.model.dungeon.factory;

import drippyspelunk.model.dungeon.entity.asset.HealthPotion;
import drippyspelunk.model.dungeon.entity.asset.Potion;

/**
 * A factory class for creating various Potion instances.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class PotionFactory {

    public static final String TYPE_HEALING = "healing";
    // Add more types as needed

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

            default -> throw new IllegalArgumentException("Unknown Potion type: " + theType);
        };
    }
}