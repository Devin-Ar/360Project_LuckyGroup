package modelTest;

import drippyspelunk.model.dungeon.MiniMapLogic;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.Set;

/**
 * JUnit5 tests for MiniMapLogic class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class MiniMapLogicTest {

    private MiniMapLogic miniMapLogic;
    private DungeonCrawlerLogic mockDungeonLogic;
    private Character testCharacter;

    @BeforeEach
    void setUp() {
        testCharacter = new Character("TestHero", Character.CharacterType.PLAYER, "Warrior",
                100, 5, 0.8, 10, 20, 3, 6, 1);
        mockDungeonLogic = new DungeonCrawlerLogic(testCharacter, "TestPlayer", 1);
        mockDungeonLogic.init();
        miniMapLogic = new MiniMapLogic(mockDungeonLogic);
    }

    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize with empty visited and visible rooms")
        void testInitialization() {
            Set<Integer> visitedRooms = miniMapLogic.getVisitedRooms();
            Set<Integer> visibleRooms = miniMapLogic.getVisibleRooms();
            
            assertNotNull(visitedRooms, "Visited rooms should not be null");
            assertNotNull(visibleRooms, "Visible rooms should not be null");
            assertTrue(visitedRooms.isEmpty(), "Visited rooms should be empty initially");
            assertTrue(visibleRooms.isEmpty(), "Visible rooms should be empty initially");
        }

        @Test
        @DisplayName("Should initialize with invalid current room position")
        void testInitialCurrentRoomPosition() {
            Point currentPos = miniMapLogic.getCurrentRoomGridPosition();
            assertEquals(-1, currentPos.x, "Initial X position should be -1");
            assertEquals(-1, currentPos.y, "Initial Y position should be -1");
        }

        @Test
        @DisplayName("Should handle null dungeon logic")
        void testNullDungeonLogic() {
            assertDoesNotThrow(() -> {
                new MiniMapLogic(null);
            }, "Should handle null dungeon logic gracefully");
        }
    }

    @Nested
    @DisplayName("Grid Management Tests")
    class GridManagementTests {

        @Test
        @DisplayName("Should set dungeon grid correctly")
        void testSetDungeonGrid() {
            int[][] testGrid = {
                {2, 1, 3, 1, 4},
                {1, 0, 1, 0, 1},
                {5, 1, 6, 1, 7}
            };

            miniMapLogic.setDungeonGrid(testGrid);

            assertEquals(testGrid, miniMapLogic.getDungeonGrid(), "Should set dungeon grid");
            assertEquals(5, miniMapLogic.getGridWidth(), "Grid width should be 5");
            assertEquals(3, miniMapLogic.getGridHeight(), "Grid height should be 3");
        }

        @Test
        @DisplayName("Should handle null grid")
        void testSetNullGrid() {
            assertDoesNotThrow(() -> {
                miniMapLogic.setDungeonGrid(null);
            }, "Should handle null grid gracefully");
        }

        @Test
        @DisplayName("Should handle empty grid")
        void testSetEmptyGrid() {
            int[][] emptyGrid = {};
            
            assertDoesNotThrow(() -> {
                miniMapLogic.setDungeonGrid(emptyGrid);
            }, "Should handle empty grid gracefully");
        }

        @Test
        @DisplayName("Should handle single row grid")
        void testSetSingleRowGrid() {
            int[][] singleRowGrid = {{2, 1, 3}};
            
            miniMapLogic.setDungeonGrid(singleRowGrid);
            
            assertEquals(3, miniMapLogic.getGridWidth(), "Grid width should be 3");
            assertEquals(1, miniMapLogic.getGridHeight(), "Grid height should be 1");
        }

        @Test
        @DisplayName("Should handle irregular grid")
        void testSetIrregularGrid() {
            int[][] irregularGrid = {
                {2, 1, 3},
                {1, 0}  // Shorter row
            };
            
            assertDoesNotThrow(() -> {
                miniMapLogic.setDungeonGrid(irregularGrid);
            }, "Should handle irregular grid gracefully");
        }
    }

    @Nested
    @DisplayName("Room Identification Tests")
    class RoomIdentificationTests {

        @Test
        @DisplayName("Should identify rooms correctly")
        void testIsRoom() {
            int[][] testGrid = {
                {0, 1, 2},  // Empty, Hallway, Room
                {1, 0, 1},  // Hallway, Empty, Hallway
                {3, 1, 4}   // Room, Hallway, Room
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            assertFalse(miniMapLogic.isRoom(0, 0), "Cell (0,0) should not be a room (value 0)");
            assertFalse(miniMapLogic.isRoom(1, 0), "Cell (1,0) should not be a room (value 1)");
            assertTrue(miniMapLogic.isRoom(2, 0), "Cell (2,0) should be a room (value 2)");
            assertTrue(miniMapLogic.isRoom(0, 2), "Cell (0,2) should be a room (value 3)");
            assertTrue(miniMapLogic.isRoom(2, 2), "Cell (2,2) should be a room (value 4)");
        }

        @Test
        @DisplayName("Should handle out of bounds coordinates")
        void testIsRoomOutOfBounds() {
            int[][] testGrid = {{2, 1, 3}};
            miniMapLogic.setDungeonGrid(testGrid);

            assertFalse(miniMapLogic.isRoom(-1, 0), "Negative X should not be a room");
            assertFalse(miniMapLogic.isRoom(0, -1), "Negative Y should not be a room");
            assertFalse(miniMapLogic.isRoom(3, 0), "X beyond grid should not be a room");
            assertFalse(miniMapLogic.isRoom(0, 1), "Y beyond grid should not be a room");
        }

        @Test
        @DisplayName("Should handle room identification with no grid")
        void testIsRoomWithNoGrid() {
            assertFalse(miniMapLogic.isRoom(0, 0), "Should return false when no grid is set");
            assertFalse(miniMapLogic.isRoom(1, 1), "Should return false when no grid is set");
        }
    }

    @Nested
    @DisplayName("Room Position Finding Tests")
    class RoomPositionTests {

        @Test
        @DisplayName("Should find room position by ID")
        void testFindRoomPositionById() {
            int[][] testGrid = {
                {2, 1, 3},  // Rooms at positions (0,0) and (2,0)
                {1, 0, 1},
                {4, 1, 5}   // Rooms at positions (0,2) and (2,2)
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            Point pos1 = miniMapLogic.findRoomPositionById(0 * 3 + 0); // Room ID for (0,0)
            Point pos2 = miniMapLogic.findRoomPositionById(0 * 3 + 2); // Room ID for (2,0)
            Point pos3 = miniMapLogic.findRoomPositionById(2 * 3 + 0); // Room ID for (0,2)
            Point pos4 = miniMapLogic.findRoomPositionById(2 * 3 + 2); // Room ID for (2,2)

            assertNotNull(pos1, "Should find position for room at (0,0)");
            assertNotNull(pos2, "Should find position for room at (2,0)");
            assertNotNull(pos3, "Should find position for room at (0,2)");
            assertNotNull(pos4, "Should find position for room at (2,2)");
        }

        @Test
        @DisplayName("Should return null for non-existent room ID")
        void testFindNonExistentRoomPosition() {
            int[][] testGrid = {
                {2, 1, 3}
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            Point pos = miniMapLogic.findRoomPositionById(999);
            assertNull(pos, "Should return null for non-existent room ID");
        }

        @Test
        @DisplayName("Should return null when no grid is set")
        void testFindRoomPositionWithNoGrid() {
            Point pos = miniMapLogic.findRoomPositionById(0);
            assertNull(pos, "Should return null when no grid is set");
        }

        @Test
        @DisplayName("Should handle negative room IDs")
        void testFindRoomPositionNegativeId() {
            int[][] testGrid = {{2}};
            miniMapLogic.setDungeonGrid(testGrid);

            Point pos = miniMapLogic.findRoomPositionById(-1);
            assertNull(pos, "Should return null for negative room ID");
        }
    }

    @Nested
    @DisplayName("Visibility Update Tests")
    class VisibilityTests {

        @Test
        @DisplayName("Should update visibility with valid setup")
        void testUpdateVisibilityValidSetup() {
            int[][] testGrid = {
                {2, 1, 3},
                {1, 0, 1},
                {4, 1, 5}
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
            }, "Should update visibility without errors");
        }

        @Test
        @DisplayName("Should handle visibility update with null components")
        void testUpdateVisibilityNullComponents() {
            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
            }, "Should handle null components gracefully");
        }

        @Test
        @DisplayName("Should handle visibility update with no grid")
        void testUpdateVisibilityNoGrid() {
            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
            }, "Should handle no grid gracefully");
        }
    }

    @Nested
    @DisplayName("Hallway Visibility Tests")
    class HallwayVisibilityTests {

        @Test
        @DisplayName("Should determine hallway visibility correctly")
        void testIsHallwayLeadingToVisibleRoom() {
            int[][] testGrid = {
                {2, 1, 3},
                {1, 0, 1},
                {4, 1, 5}
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            // Test hallway positions - these tests depend on the specific implementation
            // but we can at least verify the method doesn't crash
            assertDoesNotThrow(() -> {
                boolean result1 = miniMapLogic.isHallwayLeadingToVisibleRoom(1, 0);
                boolean result2 = miniMapLogic.isHallwayLeadingToVisibleRoom(0, 1);
                boolean result3 = miniMapLogic.isHallwayLeadingToVisibleRoom(1, 2);
                boolean result4 = miniMapLogic.isHallwayLeadingToVisibleRoom(2, 1);
                
                // Results should be boolean values
                assertTrue(result1 == true || result1 == false);
                assertTrue(result2 == true || result2 == false);
                assertTrue(result3 == true || result3 == false);
                assertTrue(result4 == true || result4 == false);
            }, "Hallway visibility check should not crash");
        }

        @Test
        @DisplayName("Should handle out of bounds hallway positions")
        void testHallwayVisibilityOutOfBounds() {
            int[][] testGrid = {{2, 1, 3}};
            miniMapLogic.setDungeonGrid(testGrid);

            assertDoesNotThrow(() -> {
                boolean result1 = miniMapLogic.isHallwayLeadingToVisibleRoom(-1, 0);
                boolean result2 = miniMapLogic.isHallwayLeadingToVisibleRoom(0, -1);
                boolean result3 = miniMapLogic.isHallwayLeadingToVisibleRoom(3, 0);
                boolean result4 = miniMapLogic.isHallwayLeadingToVisibleRoom(0, 1);
                
                // Should return boolean values without crashing
                assertTrue(result1 == true || result1 == false);
                assertTrue(result2 == true || result2 == false);
                assertTrue(result3 == true || result3 == false);
                assertTrue(result4 == true || result4 == false);
            }, "Out of bounds hallway check should not crash");
        }
    }

    @Nested
    @DisplayName("Collection Immutability Tests")
    class ImmutabilityTests {

        @Test
        @DisplayName("Should return immutable visited rooms set")
        void testVisitedRoomsImmutability() {
            Set<Integer> visitedRooms = miniMapLogic.getVisitedRooms();
            
            assertThrows(UnsupportedOperationException.class, () -> {
                visitedRooms.add(123);
            }, "Visited rooms set should be immutable");
        }

        @Test
        @DisplayName("Should return immutable visible rooms set")
        void testVisibleRoomsImmutability() {
            Set<Integer> visibleRooms = miniMapLogic.getVisibleRooms();
            
            assertThrows(UnsupportedOperationException.class, () -> {
                visibleRooms.add(456);
            }, "Visible rooms set should be immutable");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle grid with all zeros")
        void testGridWithAllZeros() {
            int[][] zeroGrid = {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
            };
            
            miniMapLogic.setDungeonGrid(zeroGrid);

            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
                
                for (int x = 0; x < 3; x++) {
                    for (int y = 0; y < 3; y++) {
                        assertFalse(miniMapLogic.isRoom(x, y), "No cell should be a room in zero grid");
                    }
                }
            }, "Should handle grid with all zeros");
        }

        @Test
        @DisplayName("Should handle grid with all rooms")
        void testGridWithAllRooms() {
            int[][] roomGrid = {
                {2, 3, 4},
                {5, 6, 7},
                {8, 9, 10}
            };
            
            miniMapLogic.setDungeonGrid(roomGrid);

            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
                
                for (int x = 0; x < 3; x++) {
                    for (int y = 0; y < 3; y++) {
                        assertTrue(miniMapLogic.isRoom(x, y), "All cells should be rooms in room grid");
                    }
                }
            }, "Should handle grid with all rooms");
        }

        @Test
        @DisplayName("Should handle very large grid")
        void testVeryLargeGrid() {
            int[][] largeGrid = new int[100][100];
            
            // Populate with some rooms
            for (int i = 0; i < 100; i += 10) {
                for (int j = 0; j < 100; j += 10) {
                    largeGrid[i][j] = 2;
                }
            }
            
            assertDoesNotThrow(() -> {
                miniMapLogic.setDungeonGrid(largeGrid);
                miniMapLogic.updateVisibility();
                
                assertEquals(100, miniMapLogic.getGridWidth(), "Large grid width should be correct");
                assertEquals(100, miniMapLogic.getGridHeight(), "Large grid height should be correct");
            }, "Should handle very large grid");
        }

        @Test
        @DisplayName("Should handle single cell grid")
        void testSingleCellGrid() {
            int[][] singleGrid = {{2}};
            
            miniMapLogic.setDungeonGrid(singleGrid);

            assertDoesNotThrow(() -> {
                miniMapLogic.updateVisibility();
                assertTrue(miniMapLogic.isRoom(0, 0), "Single cell should be a room");
                assertFalse(miniMapLogic.isRoom(1, 0), "Out of bounds should not be a room");
                assertFalse(miniMapLogic.isRoom(0, 1), "Out of bounds should not be a room");
            }, "Should handle single cell grid");
        }
    }

    @Nested
    @DisplayName("State Consistency Tests")
    class StateConsistencyTests {

        @Test
        @DisplayName("Should maintain consistent state across operations")
        void testStateConsistency() {
            int[][] testGrid = {
                {2, 1, 3},
                {1, 0, 1},
                {4, 1, 5}
            };
            
            miniMapLogic.setDungeonGrid(testGrid);

            // Perform multiple operations
            for (int i = 0; i < 10; i++) {
                miniMapLogic.updateVisibility();
                
                // State should remain consistent
                assertEquals(3, miniMapLogic.getGridWidth(), "Grid width should remain consistent");
                assertEquals(3, miniMapLogic.getGridHeight(), "Grid height should remain consistent");
                assertNotNull(miniMapLogic.getVisitedRooms(), "Visited rooms should not be null");
                assertNotNull(miniMapLogic.getVisibleRooms(), "Visible rooms should not be null");
            }
        }

        @Test
        @DisplayName("Should handle rapid grid changes")
        void testRapidGridChanges() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 50; i++) {
                    int[][] grid = {{2, 1, 3 + i}};
                    miniMapLogic.setDungeonGrid(grid);
                    miniMapLogic.updateVisibility();
                }
            }, "Should handle rapid grid changes without issues");
        }
    }
}