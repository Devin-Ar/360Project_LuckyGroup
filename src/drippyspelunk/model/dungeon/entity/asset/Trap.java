package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

import java.util.Random;
import java.util.random.RandomGenerator;

/* Trap Types:
 1: Health Loss
 2: Vision reduction
 3: Slowness effect for a time
 4: Health and Vision Loss
 5: Health and Speed Loss
 6: Speed and Vision loss
 7: Speed and Vision and Health loss

*/

/**
 * A Trap object within the dungeon.
 * Currently just exists as a placeholder.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class Trap extends GameObject {

    private final Random random = new Random();


    public Trap(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
    }

    @Override
    public void update() {
        int severity = random.nextInt(7); // Assuming 7 possible trap types
        // How do we affect the player from within here? Should it be done in a different method or in the logic function?
    }
}