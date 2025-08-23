package modelTest;

import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.MiniMapLogic;
import drippyspelunk.model.dungeon.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MiniMapLogic Test Suite")
class MiniMapLogicTest {

    private DungeonCrawlerLogic myLogic;
    private MiniMapLogic myMiniMapLogic;
    private int[][] myDungeonGrid;
    private static final int PLAYER_INIT_DIFFICULTY = 1;

    @BeforeEach
    void setUp() throws Exception {
        RoomConfigManager.initialize();

        myLogic = new DungeonCrawlerLogic(null, "TestPlayer", PLAYER_INIT_DIFFICULTY);
        myLogic.init();

        myDungeonGrid = getPrivateField(myLogic, "myDungeonGrid");

        myMiniMapLogic = new MiniMapLogic(myLogic);
        myMiniMapLogic.setDungeonGrid(myDungeonGrid);
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(final Object theObj, final String theFieldName) throws NoSuchFieldException, IllegalAccessException {
        Field theField = theObj.getClass().getDeclaredField(theFieldName);
        theField.setAccessible(true);
        return (T) theField.get(theObj);
    }

    private void setPrivateField(final Object theObj, final Object theValue) throws NoSuchFieldException, IllegalAccessException {
        Field theField = theObj.getClass().getDeclaredField("myCurrentRoom");
        theField.setAccessible(true);
        theField.set(theObj, theValue);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {
        @Test
        @DisplayName("testConstructorInitialization: Ensure fields are initialized correctly")
        void testConstructorInitialization() {
            assertNotNull(myMiniMapLogic.getVisitedRooms(), "Visited rooms set should not be null.");
            assertNotNull(myMiniMapLogic.getVisibleRooms(), "Visible rooms set should not be null.");
            assertTrue(myMiniMapLogic.getVisitedRooms().isEmpty(), "Visited rooms set should be empty initially.");
            assertTrue(myMiniMapLogic.getVisibleRooms().isEmpty(), "Visible rooms set should be empty initially.");
            assertEquals(new Point(-1, -1), myMiniMapLogic.getCurrentRoomGridPosition(), "Current room position should be uninitialized.");
        }
    }

    @Nested
    @DisplayName("SetDungeonGrid Tests")
    class SetDungeonGridTests {
        @Test
        @DisplayName("testSetDungeonGridValidInput: Correctly sets a valid grid")
        void testSetDungeonGridValidInput() {
            assertNotNull(myMiniMapLogic.getDungeonGrid(), "Dungeon grid should be set.");
            assertTrue(myMiniMapLogic.getGridHeight() > 0, "Grid height should be correct.");
            assertTrue(myMiniMapLogic.getGridWidth() > 0, "Grid width should be correct.");
        }

        @Test
        @DisplayName("testSetDungeonGridEmptyInput: Handles empty grid gracefully")
        void testSetDungeonGridEmptyInput() {
            myMiniMapLogic.setDungeonGrid(new int[][]{});
            assertNotNull(myMiniMapLogic.getDungeonGrid(), "Dungeon grid should not be null.");
        }
    }

    @Nested
    @DisplayName("Update Visibility Tests")
    class UpdateVisibilityTests {

        @Test
        @DisplayName("testUpdateVisibilityMultipleCalls: State is correctly updated over multiple calls")
        void testUpdateVisibilityMultipleCalls() throws Exception {
            myMiniMapLogic.updateVisibility();
            int myInitialVisitedSize = myMiniMapLogic.getVisitedRooms().size();

            Map<Integer, Room> myRooms = getPrivateField(myLogic, "myRooms");

            Room myAdjacentRoom = findAdjacentRoom(myRooms);
            if (myAdjacentRoom != null) {
                setPrivateField(myLogic, myAdjacentRoom);
            } else {
                fail("Could not find an adjacent room to test movement.");
                return;
            }

            myMiniMapLogic.updateVisibility();

            assertTrue(myMiniMapLogic.getVisitedRooms().size() > myInitialVisitedSize, "Visited rooms should grow after a move.");
            assertTrue(myMiniMapLogic.getVisibleRooms().contains(myAdjacentRoom.getRoomID()), "The new room should be visible.");
        }

        private Room findAdjacentRoom(final Map<Integer, Room> theRooms) {
            for (Room theRoom : theRooms.values()) {
                if (!theRoom.getDoors().isEmpty()) {
                    int theTargetId = theRoom.getDoors().getFirst().getTargetRoomId();
                    return theRooms.get(theTargetId);
                }
            }
            return null;
        }
    }

    @Nested
    @DisplayName("Helper Method Tests")
    class HelperMethodTests {
        @Test
        @DisplayName("testIsRoomValidCoordinates: Correctly identifies a room")
        void testIsRoomValidCoordinates() {
            Point myRoomCoord = findRoomPositionInGrid();
            assertNotNull(myRoomCoord, "Could not find a room to test.");
            assertTrue(myMiniMapLogic.isRoom(myRoomCoord.x, myRoomCoord.y));
        }

        @Test
        @DisplayName("testIsRoomInvalidCoordinates: Correctly identifies non-room coordinates")
        void testIsRoomInvalidCoordinates() {
            assertFalse(myMiniMapLogic.isRoom(-1, 0));
            assertFalse(myMiniMapLogic.isRoom(100, 100));
            assertFalse(myMiniMapLogic.isRoom(0, 0));
        }


        private Point findRoomPositionInGrid() {
            for (int theY = 0; theY < myDungeonGrid.length; theY++) {
                for (int theX = 0; theX < myDungeonGrid[0].length; theX++) {
                    if (myDungeonGrid[theY][theX] >= 2) {
                        return new Point(theX, theY);
                    }
                }
            }
            return null;
        }
    }
}