package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

import java.util.List;

/**
 * A Chest object within the dungeon.
 * Can hold items
 *
 * @author Devin Arroyo
 * @version 1.1
 */
public class Chest extends GameObject {

    private boolean myIsOpen;

    public Chest(int theX, int theY, int theWidth, int theHeight) {
        super(theX, theY, theWidth, theHeight);
        myIsOpen = false;
    }

    public boolean isOpen() {
        return myIsOpen;
    }

    public void open() {
        if (!myIsOpen) {
            myIsOpen = true;
        }
    }

    @Override
    public void update() {
    }
}