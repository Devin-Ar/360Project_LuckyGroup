package modelTest;

import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.ActiveBomb;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Room Unit Tests")
class RoomTest {

    private Room myRoom;
    private static final int ROOM_ID = 1;
    private static final String ROOM_NAME = "Test Room";

    private static class TestGameObject extends GameObject {
        public TestGameObject(int theX, int theY) {
            super(theX, theY, 32, 32);
        }

        @Override
        public void update() {
        }
    }

    @BeforeEach
    void setUp() {
        myRoom = new Room(ROOM_ID, ROOM_NAME);
    }

    @Test
    @DisplayName("Constructor initializes room with correct ID and name")
    void testConstructor() {
        assertEquals(ROOM_ID, myRoom.getRoomID(), "Room ID should be initialized correctly.");
        assertEquals(ROOM_NAME, myRoom.getRoomName(), "Room name should be initialized correctly.");
        assertTrue(myRoom.getGameObjects().isEmpty(), "GameObject list should be empty on creation.");
        assertTrue(myRoom.getFloorObjects().isEmpty(), "FloorObject list should be empty on creation.");
        assertTrue(myRoom.getDoors().isEmpty(), "Door list should be empty on creation.");
    }

    @Test
    @DisplayName("addObject() adds a GameObject to the list")
    void testAddObject() {
        GameObject myObj = new TestGameObject(50, 50);
        myRoom.addObject(myObj);
        assertEquals(1, myRoom.getGameObjects().size(), "GameObject list should contain one object.");
        assertTrue(myRoom.getGameObjects().contains(myObj), "The added object should be in the list.");
    }

    @Test
    @DisplayName("addFloorObject() adds a GameObject to the floor list")
    void testAddFloorObject() {
        GameObject myObj = new TestGameObject(50, 50);
        myRoom.addFloorObject(myObj);
        assertEquals(1, myRoom.getFloorObjects().size(), "FloorObject list should contain one object.");
        assertTrue(myRoom.getFloorObjects().contains(myObj), "The added object should be in the floor list.");
    }

    @Test
    @DisplayName("addDoor() adds a Door to both lists")
    void testAddDoor() {
        Door myDoor = new Door(100, 100, 32, 32, 2, Door.NORTH);
        myRoom.addDoor(myDoor);
        assertEquals(1, myRoom.getGameObjects().size(), "GameObject list should contain the door.");
        assertEquals(1, myRoom.getDoors().size(), "Door list should contain the door.");
        assertTrue(myRoom.getGameObjects().contains(myDoor), "GameObject list should contain the door instance.");
        assertTrue(myRoom.getDoors().contains(myDoor), "Door list should contain the door instance.");
    }

    @Test
    @DisplayName("addObject() adds ActiveBomb to both lists")
    void testAddActiveBomb() {
        ActiveBomb myBomb = new ActiveBomb(50, 50);
        myRoom.addObject(myBomb);
        assertEquals(1, myRoom.getGameObjects().size(), "GameObject list should contain the bomb.");
        assertEquals(1, myRoom.getActiveBombs().size(), "ActiveBomb list should contain the bomb.");
        assertTrue(myRoom.getGameObjects().contains(myBomb), "GameObject list should contain the bomb instance.");
        assertTrue(myRoom.getActiveBombs().contains(myBomb), "ActiveBomb list should contain the bomb instance.");
    }

    @Test
    @DisplayName("removeObject() correctly removes a GameObject")
    void testRemoveObject() {
        GameObject myObj = new TestGameObject(50, 50);
        myRoom.addObject(myObj);
        myRoom.removeObject(myObj);
        assertEquals(0, myRoom.getGameObjects().size(), "GameObject list should be empty after removal.");
        assertFalse(myRoom.getGameObjects().contains(myObj), "The object should be removed from the list.");
    }

    @Test
    @DisplayName("removeObject() correctly removes an ActiveBomb from both lists")
    void testRemoveActiveBomb() {
        ActiveBomb myBomb = new ActiveBomb(50, 50);
        myRoom.addObject(myBomb);
        myRoom.removeObject(myBomb);
        assertEquals(0, myRoom.getGameObjects().size(), "GameObject list should be empty after bomb removal.");
        assertEquals(0, myRoom.getActiveBombs().size(), "ActiveBomb list should be empty after bomb removal.");
    }

    @Test
    @DisplayName("removeObjects() correctly removes a list of objects")
    void testRemoveObjectsList() {
        GameObject myObj1 = new TestGameObject(50, 50);
        GameObject myObj2 = new TestGameObject(100, 100);
        myRoom.addObject(myObj1);
        myRoom.addObject(myObj2);

        myRoom.removeObjects(List.of(myObj1, myObj2));
        assertEquals(0, myRoom.getGameObjects().size(), "GameObject list should be empty after removing a list of objects.");
    }

    @Test
    @DisplayName("getEnemies() returns only Enemy objects")
    void testGetEnemies() {
        Enemy myEnemy = new Enemy(0, 0, 0, 0, new Character());
        GameObject myOtherObj = new TestGameObject(50, 50);
        myRoom.addObject(myEnemy);
        myRoom.addObject(myOtherObj);

        List<Enemy> myEnemies = myRoom.getEnemies();
        assertEquals(1, myEnemies.size(), "Should only retrieve one enemy object.");
        assertTrue(myEnemies.contains(myEnemy), "The list should contain the enemy instance.");
    }

    @Test
    @DisplayName("getObjectsInRoom() returns non-Enemy and non-Door objects")
    void testGetObjectsInRoom() {
        Enemy myEnemy = new Enemy(0, 0, 0, 0, new Character());
        Door myDoor = new Door(100, 100, 32, 32, 2, Door.NORTH);
        GameObject myOtherObj = new TestGameObject(50, 50);
        ActiveBomb myBomb = new ActiveBomb(200, 200);

        myRoom.addObject(myEnemy);
        myRoom.addDoor(myDoor);
        myRoom.addObject(myOtherObj);
        myRoom.addObject(myBomb);

        List<GameObject> myObjects = myRoom.getObjectsInRoom();
        assertEquals(2, myObjects.size(), "Should retrieve only the TestGameObject and ActiveBomb.");
        assertFalse(myObjects.contains(myEnemy), "The list should not contain the enemy.");
        assertFalse(myObjects.contains(myDoor), "The list should not contain the door.");
        assertTrue(myObjects.contains(myOtherObj), "The list should contain the regular GameObject.");
        assertTrue(myObjects.contains(myBomb), "The list should contain the ActiveBomb.");
    }

    @Test
    @DisplayName("getSpawnPoint() returns a valid, non-occupied point")
    void testGetSpawnPoint() {
        GameObject myOccupyingObject = new TestGameObject(
                Room.TILE_SIZE + 4 * Room.TILE_SIZE,
                Room.TILE_SIZE + 4 * Room.TILE_SIZE
        );
        myRoom.addObject(myOccupyingObject);

        Point mySpawnPoint = myRoom.getSpawnPoint();
        assertNotNull(mySpawnPoint, "Spawn point should not be null.");

        assertTrue(mySpawnPoint.x >= Room.TILE_SIZE && mySpawnPoint.x <= (Room.GRID_WIDTH - 2) * Room.TILE_SIZE + Room.TILE_SIZE, "Spawn point X should be within bounds.");
        assertTrue(mySpawnPoint.y >= Room.TILE_SIZE && mySpawnPoint.y <= (Room.GRID_HEIGHT - 2) * Room.TILE_SIZE + Room.TILE_SIZE, "Spawn point Y should be within bounds.");

        GameObject myTempSpawnObject = new TestGameObject(mySpawnPoint.x, mySpawnPoint.y);
        assertFalse(myTempSpawnObject.getBounds().intersects(myOccupyingObject.getBounds()), "Spawn point should not collide with existing objects.");
    }

    @Test
    @DisplayName("Getters return unmodifiable lists")
    void testUnmodifiableLists() {
        GameObject myObj = new TestGameObject(10, 10);
        myRoom.addObject(myObj);

        List<GameObject> myGameObjects = myRoom.getGameObjects();
        assertThrows(UnsupportedOperationException.class, () -> {
            myGameObjects.add(new TestGameObject(20, 20));
        }, "The list returned by getGameObjects should be unmodifiable.");

        List<Door> myDoors = myRoom.getDoors();
        assertThrows(UnsupportedOperationException.class, () -> {
            myDoors.add(new Door(0, 0, 0, 0, 0, 0));
        }, "The list returned by getDoors should be unmodifiable.");

        List<Enemy> myEnemies = myRoom.getEnemies();
        assertThrows(UnsupportedOperationException.class, () -> {
            myEnemies.add(new Enemy(0, 0, 0, 0, new Character()));
        }, "The list returned by getEnemies should be unmodifiable.");

        List<ActiveBomb> myActiveBombs = myRoom.getActiveBombs();
        assertThrows(UnsupportedOperationException.class, () -> {
            myActiveBombs.add(new ActiveBomb(0, 0));
        }, "The list returned by getActiveBombs should be unmodifiable.");
    }
}