package modelTest;

import drippyspelunk.model.dungeon.Room;
import drippyspelunk.model.dungeon.RoomGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("RoomGenerator Test Suite")
class RoomGeneratorTest {

    private static final int TILE_SIZE = Room.TILE_SIZE;
    private static final int BIOME = 1;

    private Room myRoom;

    @BeforeEach
    void setUp() {
        myRoom = new Room(1, "Test Room");
    }

    @Nested
    @DisplayName("Room Layout Tests")
    class RoomLayoutTests {
        @Test
        @DisplayName("generateRoomLayout: Correctly generates walls and handles a single door")
        void testGenerateRoomLayout_SingleDoor() {
            int[][] myLayout = {
                    {1, 1, 1, 1, 1},
                    {1, 0, 0, 0, 1},
                    {1, 0, 0, 0, 1},
                    {1, 0, 0, 0, 1},
                    {1, 1, 1, 1, 1}
            };
            List<Rectangle> myDoorBounds = new ArrayList<>();
            myDoorBounds.add(new Rectangle(2 * TILE_SIZE, 0, TILE_SIZE, TILE_SIZE));

            RoomGenerator.generateRoomLayout(myRoom, myDoorBounds, myLayout, BIOME);

            assertEquals(15, myRoom.getGameObjects().size(), "Expected 15 walls to be added.");
        }

        @Test
        @DisplayName("generateRoomLayout: Correctly handles multiple doors")
        void testGenerateRoomLayout_MultipleDoors() {
            int[][] myLayout = {
                    {1, 1, 1, 1, 1},
                    {1, 0, 0, 0, 1},
                    {1, 1, 1, 1, 1}
            };
            List<Rectangle> myDoorBounds = new ArrayList<>();
            myDoorBounds.add(new Rectangle(2 * TILE_SIZE, 0, TILE_SIZE, TILE_SIZE));
            myDoorBounds.add(new Rectangle(4 * TILE_SIZE, TILE_SIZE, TILE_SIZE, TILE_SIZE));
            myDoorBounds.add(new Rectangle(0, TILE_SIZE, TILE_SIZE, TILE_SIZE));

            RoomGenerator.generateRoomLayout(myRoom, myDoorBounds, myLayout, BIOME);

            assertEquals(8, myRoom.getGameObjects().size(), "Expected 8 walls to be added.");
        }
    }

}