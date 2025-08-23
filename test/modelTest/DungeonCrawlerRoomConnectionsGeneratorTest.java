package modelTest;


import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.controller.database.DatabaseManager;
import drippyspelunk.model.dungeon.DungeonCrawlerRoomConnectionsGenerator;
import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.entity.asset.Door;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DungeonCrawlerRoomConnectionsGenerator Test Suite")
class DungeonCrawlerRoomConnectionsGeneratorTest {

    private DungeonCrawlerRoomConnectionsGenerator myGenerator;
    private final int[][] myGrid = {
            {0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0, 0, 0, 0},
            {0, 0, 9, 1, 2, 1, 3, 0},
            {0, 0, 0, 0, 0, 0, 0, 0}
    };

    @BeforeEach
    void setUp() {
        RoomConfigManager.initialize();
        DatabaseManager.getMyInstance();
        myGenerator = new DungeonCrawlerRoomConnectionsGenerator(1);
    }

    @Nested
    @DisplayName("CreateDungeonFromGrid Tests")
    class CreateDungeonFromGridTests {

        @Test
        @DisplayName("createDungeonFromGrid: Generates a dungeon with the correct number of rooms")
        void testCreateDungeonFromGrid_CorrectRoomCount() {
            Map<Integer, Room> rooms = myGenerator.createDungeonFromGrid(myGrid);
            assertEquals(3, rooms.size(), "Should generate exactly three rooms based on the grid.");
        }


        @Test
        @DisplayName("createDungeonFromGrid: Rooms have the correct number of doors")
        void testCreateDungeonFromGrid_CorrectDoorCount() {
            Map<Integer, Room> rooms = myGenerator.createDungeonFromGrid(myGrid);
            // Rooms are at positions (2,2), (2,4), (2,6) in the grid
            // Room IDs: rowIndex * gridWidth + columnIndex = 2 * 8 + column
            Room startRoom = rooms.get(2 * myGrid.length + 2); // 2 * 8 + 2 = 18
            assertNotNull(startRoom);
            assertEquals(1, startRoom.getDoors().size(), "The starting room should have one door.");
            Room middleRoom = rooms.get(2 * myGrid.length + 4); // 2 * 8 + 4 = 20
            assertNotNull(middleRoom);
            assertEquals(2, middleRoom.getDoors().size(), "The middle room should have two doors.");
            Room endRoom = rooms.get(2 * myGrid.length + 6); // 2 * 8 + 6 = 22
            assertNotNull(endRoom);
            assertEquals(1, endRoom.getDoors().size(), "The end room should have one door.");
        }

        @Test
        @DisplayName("createDungeonFromGrid: Doors connect to the correct rooms")
        void testCreateDungeonFromGrid_CorrectDoorConnections() {
            Map<Integer, Room> rooms = myGenerator.createDungeonFromGrid(myGrid);
            // Rooms are at positions (2,2), (2,4), (2,6) in the grid
            // Room IDs: rowIndex * gridWidth + columnIndex = 2 * 8 + column
            Room startRoom = rooms.get(2 * myGrid.length + 2); // 2 * 8 + 2 = 18
            Room middleRoom = rooms.get(2 * myGrid.length + 4); // 2 * 8 + 4 = 20
            Room endRoom = rooms.get(2 * myGrid.length + 6); // 2 * 8 + 6 = 22
            List<Door> startDoors = startRoom.getDoors();
            assertEquals(middleRoom.getRoomID(), startDoors.getFirst().getTargetRoomId(), "Door from start room should connect to middle room.");
            List<Door> middleDoors = middleRoom.getDoors();
            boolean connectsToStart = middleDoors.stream().anyMatch(d -> d.getTargetRoomId() == startRoom.getRoomID());
            boolean connectsToEnd = middleDoors.stream().anyMatch(d -> d.getTargetRoomId() == endRoom.getRoomID());
            assertTrue(connectsToStart, "Middle room should have a door connecting to the start room.");
            assertTrue(connectsToEnd, "Middle room should have a door connecting to the end room.");
            List<Door> endDoors = endRoom.getDoors();
            assertEquals(middleRoom.getRoomID(), endDoors.getFirst().getTargetRoomId(), "Door from end room should connect to middle room.");
        }
    }
}