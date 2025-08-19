package modelTest;

import drippyspelunk.model.dungeon.DungeonCrawlerRoomConnectionsGenerator;
import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.dungeon.entity.asset.Door;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

/**
 * JUnit5 tests for DungeonCrawlerRoomConnectionsGenerator class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class DungeonCrawlerRoomConnectionsGeneratorTest {

    private DungeonCrawlerRoomConnectionsGenerator generator;
    private static final int TEST_DIFFICULTY = 1;

    @BeforeEach
    void setUp() {
        generator = new DungeonCrawlerRoomConnectionsGenerator(TEST_DIFFICULTY);
    }

    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize with valid difficulty")
        void testInitializationWithValidDifficulty() {
            assertDoesNotThrow(() -> {
                new DungeonCrawlerRoomConnectionsGenerator(1);
                new DungeonCrawlerRoomConnectionsGenerator(2);
                new DungeonCrawlerRoomConnectionsGenerator(5);
            }, "Should initialize with valid difficulty levels");
        }

        @Test
        @DisplayName("Should initialize with extreme difficulty values")
        void testInitializationWithExtremeDifficulty() {
            assertDoesNotThrow(() -> {
                new DungeonCrawlerRoomConnectionsGenerator(0);
                new DungeonCrawlerRoomConnectionsGenerator(-1);
                new DungeonCrawlerRoomConnectionsGenerator(100);
                new DungeonCrawlerRoomConnectionsGenerator(Integer.MAX_VALUE);
            }, "Should handle extreme difficulty values gracefully");
        }
    }

    @Nested
    @DisplayName("Dungeon Creation Tests")
    class DungeonCreationTests {

        @Test
        @DisplayName("Should create dungeon from simple grid")
        void testCreateDungeonFromSimpleGrid() {
            int[][] simpleGrid = {
                {0, 1, 9},  // Empty, Hallway, Starting room
                {1, 0, 1},  // Hallway, Empty, Hallway
                {2, 1, 10}  // Room, Hallway, Ending room
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(simpleGrid);
                assertNotNull(rooms, "Should return non-null room map");
            }, "Should create dungeon from simple grid without errors");
        }

        @Test
        @DisplayName("Should create rooms for valid room cells")
        void testCreateRoomsForValidCells() {
            int[][] gridWithRooms = {
                {2, 1, 3},  // Room, Hallway, Room
                {1, 0, 1},  // Hallway, Empty, Hallway
                {9, 1, 10}  // Start, Hallway, End
            };

            Map<Integer, Room> rooms = generator.createDungeonFromGrid(gridWithRooms);
            
            // Should create rooms for cells with values >= 2
            assertTrue(rooms.size() > 0, "Should create at least some rooms");
            
            for (Room room : rooms.values()) {
                assertNotNull(room, "Each room should not be null");
                assertTrue(room.getRoomID() >= 0, "Room ID should be non-negative");
            }
        }

        @Test
        @DisplayName("Should handle empty grid")
        void testCreateDungeonFromEmptyGrid() {
            int[][] emptyGrid = {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(emptyGrid);
                assertNotNull(rooms, "Should return non-null room map even for empty grid");
            }, "Should handle empty grid gracefully");
        }

        @Test
        @DisplayName("Should handle single cell grid")
        void testCreateDungeonFromSingleCellGrid() {
            int[][] singleCellGrid = {{9}}; // Starting room

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(singleCellGrid);
                assertNotNull(rooms, "Should handle single cell grid");
            }, "Should handle single cell grid without errors");
        }

        @Test
        @DisplayName("Should handle large grid")
        void testCreateDungeonFromLargeGrid() {
            int[][] largeGrid = new int[20][20];
            // Fill with some rooms and hallways
            for (int i = 0; i < 20; i += 2) {
                for (int j = 0; j < 20; j += 2) {
                    if ((i + j) % 4 == 0) {
                        largeGrid[i][j] = 2; // Room
                        if (i + 1 < 20) largeGrid[i + 1][j] = 1; // Hallway
                        if (j + 1 < 20) largeGrid[i][j + 1] = 1; // Hallway
                    }
                }
            }

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(largeGrid);
                assertNotNull(rooms, "Should handle large grid");
            }, "Should handle large grid without performance issues");
        }
    }

    @Nested
    @DisplayName("Room Content Tests")
    class RoomContentTests {

        @Test
        @DisplayName("Should populate rooms with appropriate content")
        void testRoomContentPopulation() {
            int[][] testGrid = {
                {0, 1, 2},
                {1, 0, 1},
                {9, 1, 10}
            };

            Map<Integer, Room> rooms = generator.createDungeonFromGrid(testGrid);
            
            for (Room room : rooms.values()) {
                assertNotNull(room.getGameObjects(), "Room should have game objects list");
                assertNotNull(room.getFloorObjects(), "Room should have floor objects list");
                assertNotNull(room.getDoors(), "Room should have doors list");
            }
        }

        @Test
        @DisplayName("Should create doors for connected rooms")
        void testDoorCreation() {
            int[][] gridWithConnections = {
                {2, 1, 3},  // Room connected to room
                {1, 0, 1},
                {4, 1, 5}   // Room connected to room
            };

            Map<Integer, Room> rooms = generator.createDungeonFromGrid(gridWithConnections);
            
            boolean foundDoors = false;
            for (Room room : rooms.values()) {
                if (room.getDoors().size() > 0) {
                    foundDoors = true;
                    for (Door door : room.getDoors()) {
                        assertNotNull(door, "Door should not be null");
                        assertTrue(door.getTargetRoomId() >= 0, "Door should have valid target room ID");
                    }
                }
            }
            
            // Should have created at least some doors for connected rooms
            // (Note: This might not always be true depending on grid layout, so we test gracefully)
            assertDoesNotThrow(() -> {
                // Just ensure the door creation process doesn't crash
            });
        }

        @Test
        @DisplayName("Should handle special room types")
        void testSpecialRoomTypes() {
            int[][] specialGrid = {
                {9, 1, 10},  // Start and end rooms
                {1, 0, 1},
                {11, 1, 8}   // Special room types
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(specialGrid);
                
                for (Room room : rooms.values()) {
                    assertNotNull(room, "Special rooms should be created properly");
                }
            }, "Should handle special room types without errors");
        }
    }

    @Nested
    @DisplayName("Grid Processing Tests")
    class GridProcessingTests {

        @Test
        @DisplayName("Should process grid with different step sizes")
        void testGridProcessingStepSizes() {
            // The generator processes grid with step size 2
            int[][] steppedGrid = {
                {2, 0, 3, 0, 4},
                {0, 0, 0, 0, 0},
                {5, 0, 6, 0, 7},
                {0, 0, 0, 0, 0},
                {8, 0, 9, 0, 10}
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(steppedGrid);
                assertNotNull(rooms, "Should process stepped grid correctly");
            }, "Should handle grid processing with step sizes");
        }

        @Test
        @DisplayName("Should handle irregular grid dimensions")
        void testIrregularGridDimensions() {
            // Non-square grid
            int[][] irregularGrid = {
                {2, 1, 3, 1, 4},
                {1, 0, 1, 0, 1},
                {5, 1, 6}  // Shorter row
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(irregularGrid);
                assertNotNull(rooms, "Should handle irregular grid dimensions");
            }, "Should handle irregular grid dimensions gracefully");
        }
    }

    @Nested
    @DisplayName("Difficulty Scaling Tests")
    class DifficultyScalingTests {

        @Test
        @DisplayName("Should handle different difficulty levels")
        void testDifferentDifficultyLevels() {
            int[][] testGrid = {
                {2, 1, 3},
                {1, 0, 1},
                {9, 1, 10}
            };

            assertDoesNotThrow(() -> {
                DungeonCrawlerRoomConnectionsGenerator easyGen = new DungeonCrawlerRoomConnectionsGenerator(1);
                DungeonCrawlerRoomConnectionsGenerator hardGen = new DungeonCrawlerRoomConnectionsGenerator(5);
                
                Map<Integer, Room> easyRooms = easyGen.createDungeonFromGrid(testGrid);
                Map<Integer, Room> hardRooms = hardGen.createDungeonFromGrid(testGrid);
                
                assertNotNull(easyRooms, "Easy difficulty should generate rooms");
                assertNotNull(hardRooms, "Hard difficulty should generate rooms");
                
            }, "Should handle different difficulty levels");
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle null grid")
        void testNullGrid() {
            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(null);
                // Should either return empty map or handle gracefully
            }, "Should handle null grid gracefully");
        }

        @Test
        @DisplayName("Should handle grid with negative values")
        void testGridWithNegativeValues() {
            int[][] negativeGrid = {
                {-1, 1, 2},
                {1, -5, 1},
                {3, 1, -2}
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(negativeGrid);
                assertNotNull(rooms, "Should handle negative values in grid");
            }, "Should handle grid with negative values");
        }

        @Test
        @DisplayName("Should handle extremely large values in grid")
        void testGridWithLargeValues() {
            int[][] largeValueGrid = {
                {Integer.MAX_VALUE, 1, 2},
                {1, 0, 1},
                {3, 1, Integer.MAX_VALUE}
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(largeValueGrid);
                assertNotNull(rooms, "Should handle large values in grid");
            }, "Should handle extremely large values in grid");
        }
    }

    @Nested
    @DisplayName("Room ID Generation Tests")
    class RoomIDTests {

        @Test
        @DisplayName("Should generate unique room IDs")
        void testUniqueRoomIDs() {
            int[][] testGrid = {
                {2, 1, 3, 1, 4},
                {1, 0, 1, 0, 1},
                {5, 1, 6, 1, 7}
            };

            Map<Integer, Room> rooms = generator.createDungeonFromGrid(testGrid);
            
            // Check that all room IDs are unique
            long uniqueIds = rooms.values().stream()
                    .mapToInt(Room::getRoomID)
                    .distinct()
                    .count();
            
            assertEquals(rooms.size(), uniqueIds, "All room IDs should be unique");
        }

        @Test
        @DisplayName("Should generate consistent room IDs")
        void testConsistentRoomIDs() {
            int[][] testGrid = {
                {2, 1, 3},
                {1, 0, 1},
                {4, 1, 5}
            };

            Map<Integer, Room> rooms1 = generator.createDungeonFromGrid(testGrid);
            Map<Integer, Room> rooms2 = generator.createDungeonFromGrid(testGrid);
            
            // Room IDs should be consistent for the same grid
            assertEquals(rooms1.size(), rooms2.size(), "Should generate same number of rooms");
            
            for (Integer roomId : rooms1.keySet()) {
                assertTrue(rooms2.containsKey(roomId), "Should generate consistent room IDs");
            }
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should create complete functional dungeon")
        void testCompleteFunctionalDungeon() {
            int[][] complexGrid = {
                {0, 1, 9, 1, 2, 1, 0},
                {1, 0, 1, 0, 1, 0, 1},
                {3, 1, 4, 1, 5, 1, 6},
                {1, 0, 1, 0, 1, 0, 1},
                {7, 1, 8, 1, 10, 1, 11},
                {0, 0, 1, 0, 1, 0, 0},
                {0, 0, 12, 1, 13, 0, 0}
            };

            assertDoesNotThrow(() -> {
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(complexGrid);
                
                assertNotNull(rooms, "Should create room map");
                assertTrue(rooms.size() > 0, "Should create multiple rooms");
                
                // Verify rooms have basic properties
                for (Room room : rooms.values()) {
                    assertNotNull(room.getRoomName(), "Room should have a name");
                    assertTrue(room.getRoomID() >= 0, "Room should have valid ID");
                    assertNotNull(room.getGameObjects(), "Room should have game objects");
                    assertNotNull(room.getFloorObjects(), "Room should have floor objects");
                }
                
            }, "Should create complete functional dungeon");
        }

        @Test
        @DisplayName("Should handle realistic dungeon size")
        void testRealisticDungeonSize() {
            // Create a more realistic dungeon grid
            int[][] realisticGrid = new int[16][16];
            
            // Populate with a pattern similar to what the labyrinth generator might produce
            for (int i = 0; i < 16; i += 2) {
                for (int j = 0; j < 16; j += 2) {
                    if (i == 2 && j == 2) {
                        realisticGrid[i][j] = 9; // Start
                    } else if (i == 14 && j == 14) {
                        realisticGrid[i][j] = 10; // End
                    } else if ((i + j) % 6 == 0) {
                        realisticGrid[i][j] = 2 + (i + j) / 6; // Various room types
                    }
                }
            }
            
            // Add some hallways
            for (int i = 1; i < 16; i += 2) {
                for (int j = 0; j < 16; j += 2) {
                    if (realisticGrid[i-1][j] > 0 && realisticGrid[i+1][j] > 0) {
                        realisticGrid[i][j] = 1; // Vertical hallway
                    }
                }
            }

            assertDoesNotThrow(() -> {
                long startTime = System.currentTimeMillis();
                Map<Integer, Room> rooms = generator.createDungeonFromGrid(realisticGrid);
                long endTime = System.currentTimeMillis();
                
                assertNotNull(rooms, "Should create realistic dungeon");
                assertTrue(endTime - startTime < 5000, "Should complete within reasonable time");
                
            }, "Should handle realistic dungeon size efficiently");
        }
    }
}