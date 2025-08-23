package modelTest;

import drippyspelunk.model.dungeon.RoomTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RoomTemplate Test Suite")
public class RoomTemplateTest {

    private RoomTemplate myRoomTemplate;

    private final int[][] myLayout = {{1, 2}, {3, 4}};
    private final int[][] myTileset = {{5, 6}, {7, 8}};
    private final int[][] mySpawns = {{9, 10}, {11, 12}};
    private final int ENEMY_CHANCE = 50;
    private final int POTION_CHANCE = 75;
    private final int CHEST_CHANCE = 25;
    private final int BOMB_CHANCE = 10;
    private final int TRAP_CHANCE = 15;
    private final int BREAKABLE_WALL_CHANCE = 60;

    @BeforeEach
    void setUp() {
        myRoomTemplate = new RoomTemplate(
                myLayout,
                myTileset,
                mySpawns,
                ENEMY_CHANCE,
                POTION_CHANCE,
                CHEST_CHANCE,
                BOMB_CHANCE,
                TRAP_CHANCE,
                BREAKABLE_WALL_CHANCE
        );
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {
        @Test
        @DisplayName("testConstructor: Ensures all fields are initialized correctly")
        void testConstructor() {
            assertNotNull(myRoomTemplate, "RoomTemplate instance should not be null.");

            assertEquals(ENEMY_CHANCE, myRoomTemplate.getEnemyChance(), "Enemy chance should be correct.");
            assertEquals(POTION_CHANCE, myRoomTemplate.getPotionChance(), "Potion chance should be correct.");
            assertEquals(CHEST_CHANCE, myRoomTemplate.getChestChance(), "Chest chance should be correct.");
            assertEquals(BOMB_CHANCE, myRoomTemplate.getBombChance(), "Bomb chance should be correct.");
            assertEquals(TRAP_CHANCE, myRoomTemplate.getTrapChance(), "Trap chance should be correct.");
            assertEquals(BREAKABLE_WALL_CHANCE, myRoomTemplate.getBreakableWallChance(), "Breakable wall chance should be correct.");
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {
        @Test
        @DisplayName("testGetLayout: Should return the correct layout array")
        void testGetLayout() {
            assertArrayEquals(myLayout, myRoomTemplate.getLayout(), "The layout array should be the same as the one provided.");
        }

        @Test
        @DisplayName("testGetTileset: Should return the correct tileset array")
        void testGetTileset() {
            assertArrayEquals(myTileset, myRoomTemplate.getTileset(), "The tileset array should be the same as the one provided.");
        }

        @Test
        @DisplayName("testGetSpawns: Should return the correct spawns array")
        void testGetSpawns() {
            assertArrayEquals(mySpawns, myRoomTemplate.getSpawns(), "The spawns array should be the same as the one provided.");
        }

        @Test
        @DisplayName("testGetEnemyChance: Should return the correct enemy chance")
        void testGetEnemyChance() {
            assertEquals(ENEMY_CHANCE, myRoomTemplate.getEnemyChance(), "The enemy chance should be correct.");
        }

        @Test
        @DisplayName("testGetPotionChance: Should return the correct potion chance")
        void testGetPotionChance() {
            assertEquals(POTION_CHANCE, myRoomTemplate.getPotionChance(), "The potion chance should be correct.");
        }

        @Test
        @DisplayName("testGetChestChance: Should return the correct chest chance")
        void testGetChestChance() {
            assertEquals(CHEST_CHANCE, myRoomTemplate.getChestChance(), "The chest chance should be correct.");
        }

        @Test
        @DisplayName("testGetBombChance: Should return the correct bomb chance")
        void testGetBombChance() {
            assertEquals(BOMB_CHANCE, myRoomTemplate.getBombChance(), "The bomb chance should be correct.");
        }

        @Test
        @DisplayName("testGetTrapChance: Should return the correct trap chance")
        void testGetTrapChance() {
            assertEquals(TRAP_CHANCE, myRoomTemplate.getTrapChance(), "The trap chance should be correct.");
        }

        @Test
        @DisplayName("testGetBreakableWallChance: Should return the correct breakable wall chance")
        void testGetBreakableWallChance() {
            assertEquals(BREAKABLE_WALL_CHANCE, myRoomTemplate.getBreakableWallChance(), "The breakable wall chance should be correct.");
        }
    }
}