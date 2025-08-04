package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.factory.GameObjectFactory;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.Wall;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.awt.Rectangle;

/**
 * Room Object for Dungeon Crawler.
 *
 * @author Devin Arroyo
 * @author Mark Malyshev
 * @version 1.2
 */
public class Room {

    public static final int GRID_WIDTH = 15;
    public static final int GRID_HEIGHT = 13;
    public static final int TILE_SIZE = 32;

    private final String myName;
    private final List<GameObject> myRoomObjects = new ArrayList<>();
    private final List<Door> myRoomDoors = new ArrayList<>();
    private final int myRoomID;

    // The way the rooms work they can have 4 entrances and exits.
    // This is to be compatible with our current dungeon generation.
    private int myNorthExit;
    private int mySouthExit;
    private int myEastExit;
    private int myWestExit;

    private Room myNorthNeighbor;
    private Room mySouthNeighbor;
    private Room myEastNeighbor;
    private Room myWestNeighbor;

    public Room(int theRoomID, String theName) {
        myRoomID = theRoomID;
        myName = theName;

        generateGridBounds();
    }

    private void generateGridBounds() {
        // Clear any pre-existing objects
        // There shouldn't be any, but just in case.
        myRoomObjects.clear();

        // Top and Bottom Walls
        for (int x = 0; x < GRID_WIDTH; x++) {
            myRoomObjects.add(GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, x * TILE_SIZE, 0, TILE_SIZE, TILE_SIZE));
            myRoomObjects.add(GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, x * TILE_SIZE, (GRID_HEIGHT - 1) * TILE_SIZE, TILE_SIZE, TILE_SIZE));
        }

        // Left and Right Walls
        for (int y = 1; y < GRID_HEIGHT - 1; y++) {
            myRoomObjects.add(GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, 0, y * TILE_SIZE, TILE_SIZE, TILE_SIZE));
            myRoomObjects.add(GameObjectFactory.createGameObject(
                    GameObjectFactory.TYPE_WALL, (GRID_WIDTH - 1) * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE));
        }
    }

    //TargetRoomId is the room this door will open into.
    public void addDoor(int theDirection, int theTargetRoomId) {
        int doorX = 0;
        int doorY = 0;
        int doorWidth;
        int doorHeight;

        // Calculate the position for the door.
        switch (theDirection) {
            case Door.NORTH:
                doorWidth = TILE_SIZE * 3;
                doorHeight = TILE_SIZE;
                doorX = (GRID_WIDTH / 2 - (doorWidth / TILE_SIZE) / 2) * TILE_SIZE;
                myNorthExit = theTargetRoomId;
                break;
            case Door.SOUTH:
                doorWidth = TILE_SIZE * 3;
                doorHeight = TILE_SIZE;
                doorX = (GRID_WIDTH / 2 - (doorWidth / TILE_SIZE) / 2) * TILE_SIZE;
                doorY = (GRID_HEIGHT - 1) * TILE_SIZE;
                mySouthExit = theTargetRoomId;
                break;
            case Door.EAST:
                doorWidth = TILE_SIZE;
                doorHeight = TILE_SIZE * 3;
                doorX = (GRID_WIDTH - 1) * TILE_SIZE;
                doorY = (GRID_HEIGHT / 2 - (doorHeight / TILE_SIZE) / 2) * TILE_SIZE;
                myEastExit = theTargetRoomId;
                break;
            case Door.WEST:
                doorWidth = TILE_SIZE;
                doorHeight = TILE_SIZE * 3;
                doorY = (GRID_HEIGHT / 2 - (doorHeight / TILE_SIZE) / 2) * TILE_SIZE;
                myWestExit = theTargetRoomId;
                break;
            default:
                throw new IllegalArgumentException("Direction DNE: " + theDirection);
        }

        final int finalDoorX = doorX;
        final int finalDoorY = doorY;
        final int finalDoorWidth = doorWidth;
        final int finalDoorHeight = doorHeight;

        List<GameObject> wallsToRemove = new ArrayList<>();

        // Iterate through existing objects to find walls that overlap with the new door
        for (GameObject obj : myRoomObjects) {
            if (obj instanceof Wall) {
                Rectangle wallBounds = obj.getBounds();
                Rectangle doorBounds = new Rectangle(finalDoorX, finalDoorY, finalDoorWidth, finalDoorHeight);

                // If the wall touches door area, remove.
                if (wallBounds.intersects(doorBounds)) {
                    wallsToRemove.add(obj);
                }
            }
        }

        // Remove the overlapping walls
        myRoomObjects.removeAll(wallsToRemove);

        // Add the new door
        Door newDoor = (Door) GameObjectFactory.createGameObject(
                GameObjectFactory.TYPE_DOOR,
                doorX,
                doorY,
                doorWidth,
                doorHeight,
                theTargetRoomId,
                theDirection);
        myRoomObjects.add(newDoor);
        myRoomDoors.add(newDoor);
    }


    public void addObject(GameObject obj) {
        if (!myRoomObjects.contains(obj)) {
            myRoomObjects.add(obj);
        }
    }



    public int getId() {
        return myRoomID;
    }

    public String getName() {
        return myName;
    }

    public void removeObject(GameObject obj) {
        myRoomObjects.remove(obj);
    }

    public List<GameObject> getObjectsInRoom() {
        return Collections.unmodifiableList(myRoomObjects);
    }

    public List<Door> getDoorsInRoom() {
        return Collections.unmodifiableList(myRoomDoors);
    }

    public Point getSpawnPoint() {
        return new Point(TILE_SIZE, TILE_SIZE);
    }

    public int getNorthExit() {
        return myNorthExit;
    }

    public int getSouthExit() {
        return mySouthExit;
    }

    public int getEastExit() {
        return myEastExit;
    }

    public int getWestExit() {
        return myWestExit;
    }

    public boolean containsEnemyType() {  //deprecated, to be deleted
        for (Object obj : myRoomObjects) {
            if (obj instanceof Enemy) {
                return true; // Found an Enemy, so return true immediately
            }
        }
        return false; // No Enemy found after checking all objects
    }

    public ArrayList<Enemy> getEnemies() {
        ArrayList<Enemy> myEnemyObjects = new ArrayList<>();

        for (Object obj : myRoomObjects) {
            if (obj instanceof Enemy) {
                myEnemyObjects.add((Enemy) obj); // Found an Enemy
            }
        }
        return myEnemyObjects; // No Enemy found after checking all objects
    }
}