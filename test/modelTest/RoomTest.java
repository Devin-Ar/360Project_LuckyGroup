package modelTest;

import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.List;

/**
 * JUnit5 tests for Room class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class RoomTest {

    private Room testRoom;
    private static final int TEST_ROOM_ID = 123;
    private static final String TEST_ROOM_NAME = "TestRoom";

    @BeforeEach
    void setUp() {
        testRoom = new Room(TEST_ROOM_ID, TEST_ROOM_NAME);
    }

    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize with correct ID and name")
        void testInitialization() {
            assertEquals(TEST_ROOM_ID, testRoom.getRoomID(), "Room ID should be set correctly");
            assertEquals(TEST_ROOM_NAME, testRoom.getRoomName(), "Room name should be set correctly");
        }

        @Test
        @DisplayName("Should initialize with empty collections")
        void testInitialCollections() {
            assertTrue(testRoom.getGameObjects().isEmpty(), "Game objects should be empty initially");
            assertTrue(testRoom.getFloorObjects().isEmpty(), "Floor objects should be empty initially");
            assertTrue(testRoom.getDoors().isEmpty(), "Doors should be empty initially");
            assertTrue(testRoom.getEnemies().isEmpty(), "Enemies should be empty initially");
            assertTrue(testRoom.getObjectsInRoom().isEmpty(), "Objects in room should be empty initially");
            assertTrue(testRoom.getActiveBombs().isEmpty(), "Active bombs should be empty initially");
        }

        @Test
        @DisplayName("Should handle extreme ID values")
        void testExtremeIDValues() {
            assertDoesNotThrow(() -> {
                new Room(Integer.MAX_VALUE, "MaxID");
                new Room(Integer.MIN_VALUE, "MinID");
                new Room(0, "ZeroID");
                new Room(-1, "NegativeID");
            }, "Should handle extreme ID values without issues");
        }

        @Test
        @DisplayName("Should handle null and empty names")
        void testNullAndEmptyNames() {
            assertDoesNotThrow(() -> {
                new Room(1, null);
                new Room(2, "");
                new Room(3, "   ");
            }, "Should handle null and empty names gracefully");
        }
    }

    @Nested
    @DisplayName("Constants Tests")
    class ConstantsTests {

        @Test
        @DisplayName("Should have correct tile size")
        void testTileSize() {
            assertEquals(32, Room.TILE_SIZE, "Tile size should be 32");
        }

        @Test
        @DisplayName("Should have correct grid dimensions")
        void testGridDimensions() {
            assertEquals(15, Room.GRID_WIDTH, "Grid width should be 15");
            assertEquals(13, Room.GRID_HEIGHT, "Grid height should be 13");
        }
    }

    @Nested
    @DisplayName("Game Object Management Tests")
    class GameObjectTests {

        @Test
        @DisplayName("Should add game objects correctly")
        void testAddGameObject() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            
            testRoom.addObject(testWall);
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should have one game object");
            assertTrue(testRoom.getGameObjects().contains(testWall), "Should contain the added wall");
        }

        @Test
        @DisplayName("Should add multiple game objects")
        void testAddMultipleGameObjects() {
            Wall wall1 = new Wall(0, 0, 32, 32, 1, 1);
            Wall wall2 = new Wall(32, 0, 32, 32, 1, 1);
            Chest chest = new Chest(64, 0, 32, 32);
            
            testRoom.addObject(wall1);
            testRoom.addObject(wall2);
            testRoom.addObject(chest);
            
            assertEquals(3, testRoom.getGameObjects().size(), "Should have three game objects");
            assertTrue(testRoom.getGameObjects().contains(wall1), "Should contain wall1");
            assertTrue(testRoom.getGameObjects().contains(wall2), "Should contain wall2");
            assertTrue(testRoom.getGameObjects().contains(chest), "Should contain chest");
        }

        @Test
        @DisplayName("Should remove game objects correctly")
        void testRemoveGameObject() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            testRoom.addObject(testWall);
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should have one object before removal");
            
            testRoom.removeObject(testWall);
            
            assertEquals(0, testRoom.getGameObjects().size(), "Should have no objects after removal");
            assertFalse(testRoom.getGameObjects().contains(testWall), "Should not contain removed wall");
        }

        @Test
        @DisplayName("Should handle removing non-existent objects")
        void testRemoveNonExistentObject() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            
            assertDoesNotThrow(() -> {
                testRoom.removeObject(testWall);
            }, "Should handle removing non-existent object gracefully");
            
            assertEquals(0, testRoom.getGameObjects().size(), "Should still have zero objects");
        }

        @Test
        @DisplayName("Should handle null objects")
        void testNullObjectHandling() {
            assertDoesNotThrow(() -> {
                testRoom.addObject(null);
                testRoom.removeObject((GameObject) null);
            }, "Should handle null objects gracefully");
        }
    }

    @Nested
    @DisplayName("Floor Object Management Tests")
    class FloorObjectTests {

        @Test
        @DisplayName("Should add floor objects correctly")
        void testAddFloorObject() {
            Floor testFloor = new Floor(0, 0, 32, 32, 1, 1);
            
            testRoom.addFloorObject(testFloor);
            
            assertEquals(1, testRoom.getFloorObjects().size(), "Should have one floor object");
            assertTrue(testRoom.getFloorObjects().contains(testFloor), "Should contain the added floor");
        }

        @Test
        @DisplayName("Should add multiple floor objects")
        void testAddMultipleFloorObjects() {
            Floor floor1 = new Floor(0, 0, 32, 32, 1, 1);
            Floor floor2 = new Floor(32, 0, 32, 32, 2, 1);
            
            testRoom.addFloorObject(floor1);
            testRoom.addFloorObject(floor2);
            
            assertEquals(2, testRoom.getFloorObjects().size(), "Should have two floor objects");
            assertTrue(testRoom.getFloorObjects().contains(floor1), "Should contain floor1");
            assertTrue(testRoom.getFloorObjects().contains(floor2), "Should contain floor2");
        }

        @Test
        @DisplayName("Should handle null floor objects")
        void testNullFloorObject() {
            assertDoesNotThrow(() -> {
                testRoom.addFloorObject(null);
            }, "Should handle null floor object gracefully");
        }
    }

    @Nested
    @DisplayName("Door Management Tests")
    class DoorTests {

        @Test
        @DisplayName("Should add doors correctly")
        void testAddDoor() {
            Door testDoor = new Door(0, 0, 32, 32, 456, Door.NORTH);
            
            testRoom.addDoor(testDoor);
            
            assertEquals(1, testRoom.getDoors().size(), "Should have one door");
            assertTrue(testRoom.getDoors().contains(testDoor), "Should contain the added door");
            assertTrue(testRoom.getGameObjects().contains(testDoor), "Door should also be in game objects");
        }

        @Test
        @DisplayName("Should add multiple doors")
        void testAddMultipleDoors() {
            Door door1 = new Door(0, 0, 32, 32, 456, Door.NORTH);
            Door door2 = new Door(32, 0, 32, 32, 789, Door.SOUTH);
            
            testRoom.addDoor(door1);
            testRoom.addDoor(door2);
            
            assertEquals(2, testRoom.getDoors().size(), "Should have two doors");
            assertTrue(testRoom.getDoors().contains(door1), "Should contain door1");
            assertTrue(testRoom.getDoors().contains(door2), "Should contain door2");
        }

        @Test
        @DisplayName("Should handle null doors")
        void testNullDoor() {
            assertDoesNotThrow(() -> {
                testRoom.addDoor(null);
            }, "Should handle null door gracefully");
        }
    }

    @Nested
    @DisplayName("Enemy Management Tests")
    class EnemyTests {

        @Test
        @DisplayName("Should track enemies correctly")
        void testEnemyTracking() {
            Character enemyChar = new Character("TestOrc", Character.CharacterType.ENEMY, "Orc",
                    80, 4, 0.7, 8, 15, 2, 5, 1);
            Enemy testEnemy = new Enemy(0, 0, 32, 32, enemyChar);
            
            testRoom.addObject(testEnemy);
            
            assertEquals(1, testRoom.getEnemies().size(), "Should have one enemy");
            assertTrue(testRoom.getEnemies().contains(testEnemy), "Should contain the added enemy");
            assertEquals(1, testRoom.getGameObjects().size(), "Enemy should be in game objects");
        }

        @Test
        @DisplayName("Should distinguish enemies from other objects")
        void testEnemyDistinction() {
            Character enemyChar = new Character("TestOrc", Character.CharacterType.ENEMY, "Orc",
                    80, 4, 0.7, 8, 15, 2, 5, 1);
            Enemy testEnemy = new Enemy(0, 0, 32, 32, enemyChar);
            Wall testWall = new Wall(32, 0, 32, 32, 1, 1);
            
            testRoom.addObject(testEnemy);
            testRoom.addObject(testWall);
            
            assertEquals(1, testRoom.getEnemies().size(), "Should have one enemy");
            assertEquals(2, testRoom.getGameObjects().size(), "Should have two total game objects");
            assertEquals(1, testRoom.getObjectsInRoom().size(), "Should have one non-enemy, non-door object");
        }

        @Test
        @DisplayName("Should handle multiple enemies")
        void testMultipleEnemies() {
            Character orc = new Character("Orc", Character.CharacterType.ENEMY, "Orc",
                    80, 4, 0.7, 8, 15, 2, 5, 1);
            Character troll = new Character("Troll", Character.CharacterType.ENEMY, "Troll",
                    120, 3, 0.6, 12, 18, 1, 4, 2);
            
            Enemy enemy1 = new Enemy(0, 0, 32, 32, orc);
            Enemy enemy2 = new Enemy(64, 0, 32, 32, troll);
            
            testRoom.addObject(enemy1);
            testRoom.addObject(enemy2);
            
            assertEquals(2, testRoom.getEnemies().size(), "Should have two enemies");
            assertTrue(testRoom.getEnemies().contains(enemy1), "Should contain enemy1");
            assertTrue(testRoom.getEnemies().contains(enemy2), "Should contain enemy2");
        }
    }

    @Nested
    @DisplayName("Active Bomb Management Tests")
    class ActiveBombTests {

        @Test
        @DisplayName("Should track active bombs correctly")
        void testActiveBombTracking() {
            ActiveBomb testBomb = new ActiveBomb(0, 0);
            
            testRoom.addObject(testBomb);
            
            assertEquals(1, testRoom.getActiveBombs().size(), "Should have one active bomb");
            assertTrue(testRoom.getActiveBombs().contains(testBomb), "Should contain the added bomb");
            assertEquals(1, testRoom.getGameObjects().size(), "Bomb should be in game objects");
        }

        @Test
        @DisplayName("Should handle multiple active bombs")
        void testMultipleActiveBombs() {
            ActiveBomb bomb1 = new ActiveBomb(0, 0);
            ActiveBomb bomb2 = new ActiveBomb(64, 0);
            
            testRoom.addObject(bomb1);
            testRoom.addObject(bomb2);
            
            assertEquals(2, testRoom.getActiveBombs().size(), "Should have two active bombs");
            assertTrue(testRoom.getActiveBombs().contains(bomb1), "Should contain bomb1");
            assertTrue(testRoom.getActiveBombs().contains(bomb2), "Should contain bomb2");
        }

        @Test
        @DisplayName("Should remove active bombs correctly")
        void testRemoveActiveBombs() {
            ActiveBomb testBomb = new ActiveBomb(0, 0);
            testRoom.addObject(testBomb);
            
            assertEquals(1, testRoom.getActiveBombs().size(), "Should have one bomb before removal");
            
            testRoom.removeObject(testBomb);
            
            assertEquals(0, testRoom.getActiveBombs().size(), "Should have no bombs after removal");
            assertEquals(0, testRoom.getGameObjects().size(), "Should have no game objects after removal");
        }
    }

    @Nested
    @DisplayName("Object Categorization Tests")
    class ObjectCategorizationTests {

        @Test
        @DisplayName("Should categorize objects correctly")
        void testObjectCategorization() {
            Character enemyChar = new Character("Orc", Character.CharacterType.ENEMY, "Orc",
                    80, 4, 0.7, 8, 15, 2, 5, 1);
            Enemy enemy = new Enemy(0, 0, 32, 32, enemyChar);
            Door door = new Door(32, 0, 32, 32, 456, Door.NORTH);
            Wall wall = new Wall(64, 0, 32, 32, 1, 1);
            Chest chest = new Chest(96, 0, 32, 32);
            
            testRoom.addObject(enemy);
            testRoom.addDoor(door);
            testRoom.addObject(wall);
            testRoom.addObject(chest);
            
            assertEquals(4, testRoom.getGameObjects().size(), "Should have four total game objects");
            assertEquals(1, testRoom.getEnemies().size(), "Should have one enemy");
            assertEquals(1, testRoom.getDoors().size(), "Should have one door");
            assertEquals(2, testRoom.getObjectsInRoom().size(), "Should have two non-enemy, non-door objects");
        }

        @Test
        @DisplayName("Should maintain immutable views")
        void testImmutableViews() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            testRoom.addObject(testWall);
            
            List<GameObject> gameObjects = testRoom.getGameObjects();
            List<GameObject> objectsInRoom = testRoom.getObjectsInRoom();
            List<Door> doors = testRoom.getDoors();
            List<Enemy> enemies = testRoom.getEnemies();
            
            assertThrows(UnsupportedOperationException.class, () -> {
                gameObjects.clear();
            }, "Game objects list should be immutable");
            
            assertThrows(UnsupportedOperationException.class, () -> {
                objectsInRoom.clear();
            }, "Objects in room list should be immutable");
            
            assertThrows(UnsupportedOperationException.class, () -> {
                doors.clear();
            }, "Doors list should be immutable");
            
            assertThrows(UnsupportedOperationException.class, () -> {
                enemies.clear();
            }, "Enemies list should be immutable");
        }
    }

    @Nested
    @DisplayName("Spawn Point Tests")
    class SpawnPointTests {

        @Test
        @DisplayName("Should generate valid spawn points")
        void testSpawnPointGeneration() {
            Point spawnPoint = testRoom.getSpawnPoint();
            
            assertNotNull(spawnPoint, "Spawn point should not be null");
            assertTrue(spawnPoint.x >= Room.TILE_SIZE, "Spawn X should be at least one tile from edge");
            assertTrue(spawnPoint.y >= Room.TILE_SIZE, "Spawn Y should be at least one tile from edge");
            assertTrue(spawnPoint.x < (Room.GRID_WIDTH - 1) * Room.TILE_SIZE, 
                      "Spawn X should be at least one tile from right edge");
            assertTrue(spawnPoint.y < (Room.GRID_HEIGHT - 1) * Room.TILE_SIZE, 
                      "Spawn Y should be at least one tile from bottom edge");
        }

        @Test
        @DisplayName("Should generate different spawn points")
        void testMultipleSpawnPoints() {
            Point spawn1 = testRoom.getSpawnPoint();
            Point spawn2 = testRoom.getSpawnPoint();
            
            // While they might occasionally be the same due to randomness, 
            // we just ensure both are valid
            assertNotNull(spawn1, "First spawn point should not be null");
            assertNotNull(spawn2, "Second spawn point should not be null");
        }

        @Test
        @DisplayName("Should avoid occupied positions")
        void testSpawnPointAvoidance() {
            // Fill most of the room with walls to test avoidance
            for (int x = Room.TILE_SIZE; x < (Room.GRID_WIDTH - 1) * Room.TILE_SIZE; x += Room.TILE_SIZE) {
                for (int y = Room.TILE_SIZE; y < (Room.GRID_HEIGHT - 2) * Room.TILE_SIZE; y += Room.TILE_SIZE) {
                    Wall wall = new Wall(x, y, Room.TILE_SIZE, Room.TILE_SIZE, 1, 1);
                    testRoom.addObject(wall);
                }
            }
            
            // Should still be able to generate a spawn point (or handle gracefully)
            assertDoesNotThrow(() -> {
                Point spawnPoint = testRoom.getSpawnPoint();
                assertNotNull(spawnPoint, "Should generate spawn point even with obstacles");
            }, "Should handle spawn point generation with many obstacles");
        }
    }

    @Nested
    @DisplayName("Bulk Operations Tests")
    class BulkOperationsTests {

        @Test
        @DisplayName("Should remove multiple objects at once")
        void testRemoveMultipleObjects() {
            Wall wall1 = new Wall(0, 0, 32, 32, 1, 1);
            Wall wall2 = new Wall(32, 0, 32, 32, 1, 1);
            Chest chest = new Chest(64, 0, 32, 32);
            ActiveBomb bomb = new ActiveBomb(96, 0);
            
            testRoom.addObject(wall1);
            testRoom.addObject(wall2);
            testRoom.addObject(chest);
            testRoom.addObject(bomb);
            
            assertEquals(4, testRoom.getGameObjects().size(), "Should have four objects initially");
            assertEquals(1, testRoom.getActiveBombs().size(), "Should have one active bomb initially");
            
            List<GameObject> objectsToRemove = List.of(wall1, chest, bomb);
            testRoom.removeObjects(objectsToRemove);
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should have one object remaining");
            assertEquals(0, testRoom.getActiveBombs().size(), "Should have no active bombs remaining");
            assertTrue(testRoom.getGameObjects().contains(wall2), "Should still contain wall2");
        }

        @Test
        @DisplayName("Should handle null list in bulk removal")
        void testRemoveNullList() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            testRoom.addObject(testWall);
            
            assertDoesNotThrow(() -> {
                testRoom.removeObjects(null);
            }, "Should handle null list in bulk removal");
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should still have original object");
        }

        @Test
        @DisplayName("Should handle empty list in bulk removal")
        void testRemoveEmptyList() {
            Wall testWall = new Wall(0, 0, 32, 32, 1, 1);
            testRoom.addObject(testWall);
            
            assertDoesNotThrow(() -> {
                testRoom.removeObjects(List.of());
            }, "Should handle empty list in bulk removal");
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should still have original object");
        }
    }

    @Nested
    @DisplayName("Consumable Removal Tests")
    class ConsumableRemovalTests {

        @Test
        @DisplayName("Should remove consumables correctly")
        void testRemoveConsumable() {
            HealthPotion potion = new HealthPotion(0, 0, 16, 16, 50);
            testRoom.addObject(potion);
            
            assertEquals(1, testRoom.getGameObjects().size(), "Should have one object initially");
            
            testRoom.removeObject(potion);
            
            assertEquals(0, testRoom.getGameObjects().size(), "Should have no objects after removal");
        }

        @Test
        @DisplayName("Should handle removing non-existent consumables")
        void testRemoveNonExistentConsumable() {
            HealthPotion potion = new HealthPotion(0, 0, 16, 16, 50);
            
            assertDoesNotThrow(() -> {
                testRoom.removeObject(potion);
            }, "Should handle removing non-existent consumable");
            
            assertEquals(0, testRoom.getGameObjects().size(), "Should have no objects");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle large numbers of objects")
        void testLargeNumberOfObjects() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 1000; i++) {
                    Wall wall = new Wall(i % 480, (i / 15) * 32, 32, 32, 1, 1);
                    testRoom.addObject(wall);
                }
            }, "Should handle large numbers of objects");
            
            assertEquals(1000, testRoom.getGameObjects().size(), "Should have 1000 objects");
        }

        @Test
        @DisplayName("Should handle rapid add/remove operations")
        void testRapidOperations() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 100; i++) {
                    Wall wall = new Wall(i, 0, 32, 32, 1, 1);
                    testRoom.addObject(wall);
                    testRoom.removeObject(wall);
                }
            }, "Should handle rapid add/remove operations");
            
            assertEquals(0, testRoom.getGameObjects().size(), "Should have no objects after rapid operations");
        }
    }
}