package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

/**
 * A Chest object within the dungeon.
 * Can hold items (not implemented here).
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class Chest extends GameObject {

    private boolean myIsOpen;

    public Chest(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
        myIsOpen = false; // Chest starts closed
    }

    public boolean isOpen() {
        return myIsOpen;
    }

    public void open() {
        myIsOpen = true;
    }

    @Override
    public void update() {
    }
}