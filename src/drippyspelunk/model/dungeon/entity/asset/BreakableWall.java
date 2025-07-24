package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * A wall object that can be broken, specifically by a bomb.
 * Currently just exists as a placeholder and can be set to broken externally.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class BreakableWall extends GameObject {

    private boolean myIsBroken;

    public BreakableWall(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
        myIsBroken = false; // Starts intact
    }

    public boolean isBroken() {
        return myIsBroken;
    }

    public void breakWall() {
        myIsBroken = true;
    }

    @Override
    public void update() {
    }
}