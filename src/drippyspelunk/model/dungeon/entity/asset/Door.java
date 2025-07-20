package drippyspelunk.model.dungeon.entity.asset;

import drippyspelunk.model.dungeon.entity.GameObject;

import java.awt.Rectangle;

/**
 * Dungeon Doors.
 *
 * @author Devin Arroyo
 * @version 1.0
 */
public class Door extends GameObject {
    public static final int NORTH = 0;
    public static final int SOUTH = 1;
    public static final int EAST = 2;
    public static final int WEST = 3;

    private final int myTargetRoomId;
    private final int myDirection;

    public Door(int theX, int theY, int theWidth, int theHeight, int theTargetRoomId, int theDirection) {
        super(theX, theY, theWidth, theHeight);

        myTargetRoomId = theTargetRoomId;
        myDirection = theDirection;
    }

    @Override
    public Rectangle getBounds() {
        return super.getBounds();
    }

    public int getTargetRoomId() {
        return myTargetRoomId;
    }

    public int getDirection() {
        return myDirection;
    }

    @Override
    public void update() {

    }

}