package modelTest;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Player Unit Tests")
public class PlayerTest {

    private static final int START_X = 100;
    private static final int START_Y = 200;

    private Player myPlayer;

    @BeforeEach
    void setUp() {
        myPlayer = new Player(START_X, START_Y);
    }

    @Test
    @DisplayName("Default Constructor Initialization")
    void testDefaultConstructor() {
        assertNotNull(myPlayer);
        assertEquals(START_X, myPlayer.getX(), "Initial X position should be correct.");
        assertEquals(START_Y, myPlayer.getY(), "Initial Y position should be correct.");
        assertEquals(32, myPlayer.getWidth(), "Player width should be 32.");
        assertEquals(32, myPlayer.getHeight(), "Player height should be 32.");
        assertEquals(100, myPlayer.getMaxHealth(), "Default max health should be 100.");
        assertEquals(100, myPlayer.getHealth(), "Initial health should be full.");
        assertEquals(3, myPlayer.getMoveSpeed(), "Default move speed should be 3.");
        assertEquals(6, myPlayer.getVisionRange(), "Default vision range should be 6.");
        assertEquals(1, myPlayer.getLevel(), "Default level should be 1.");
        assertEquals("Adventurer", myPlayer.getCharacterClass(), "Default character class should be Adventurer.");
        assertEquals(0, myPlayer.getExperience(), "Default experience should be 0.");
        assertFalse(myPlayer.isMoving(), "Player should not be moving initially.");
        assertEquals(Player.PlayerState.STANDING_SOUTH, myPlayer.getCurrentState(), "Default state should be STANDING_SOUTH.");
        assertEquals(Player.SOUTH, myPlayer.getLastDirection(), "Default last direction should be SOUTH.");
    }

    @Test
    @DisplayName("Movement Setters and Getters")
    void testMovement() {
        assertFalse(myPlayer.isMovingUp());
        myPlayer.setMovingUp(true);
        assertTrue(myPlayer.isMovingUp());
        assertTrue(myPlayer.isMoving());

        assertFalse(myPlayer.isMovingDown());
        myPlayer.setMovingDown(true);
        assertTrue(myPlayer.isMovingDown());
        assertTrue(myPlayer.isMoving());

        assertFalse(myPlayer.isMovingLeft());
        myPlayer.setMovingLeft(true);
        assertTrue(myPlayer.isMovingLeft());
        assertTrue(myPlayer.isMoving());

        assertFalse(myPlayer.isMovingRight());
        myPlayer.setMovingRight(true);
        assertTrue(myPlayer.isMovingRight());
        assertTrue(myPlayer.isMoving());

        myPlayer.setMovingUp(false);
        myPlayer.setMovingDown(false);
        myPlayer.setMovingLeft(false);
        myPlayer.setMovingRight(false);
        assertFalse(myPlayer.isMoving(), "Player should not be moving after all movement flags are set to false.");
    }

    @Test
    @DisplayName("State and Direction Setters")
    void testStateAndDirection() {
        myPlayer.setCurrentState(Player.PlayerState.WALKING_NORTH);
        assertEquals(Player.PlayerState.WALKING_NORTH, myPlayer.getCurrentState(), "Player state should be updated.");

        myPlayer.setLastDirection(Player.EAST);
        assertEquals(Player.EAST, myPlayer.getLastDirection(), "Player last direction should be updated.");
    }

    @Test
    @DisplayName("Health and Damage")
    void testHealth() {
        myPlayer.takeDamage(50);
        assertEquals(50, myPlayer.getHealth(), "Health should decrease after taking damage.");
        assertTrue(myPlayer.isAlive(), "Player should be alive.");

        myPlayer.takeDamage(60);
        assertEquals(0, myPlayer.getHealth(), "Health should not go below zero.");
        assertFalse(myPlayer.isAlive(), "Player should not be alive when health is zero.");

        myPlayer.heal(25);
        assertEquals(25, myPlayer.getHealth(), "Health should increase after healing.");

        myPlayer.heal(100);
        assertEquals(100, myPlayer.getHealth(), "Health should not exceed max health.");
    }

    @Test
    @DisplayName("Experience and Level Up")
    void testLevelUp() {
        assertEquals(1, myPlayer.getLevel(), "Initial level should be 1.");
        assertEquals(0, myPlayer.getExperience(), "Initial experience should be 0.");

        myPlayer.addExperience(99);
        assertEquals(99, myPlayer.getExperience(), "Experience should be added.");
        assertEquals(1, myPlayer.getLevel(), "Level should not change if experience is not enough.");

        myPlayer.addExperience(1);
        assertEquals(2, myPlayer.getLevel(), "Level should increase when experience reaches the threshold.");
        assertEquals(0, myPlayer.getExperience(), "Experience should be reset after level up.");
        assertEquals(114, myPlayer.getMaxHealth(), "Max health should increase after level up.");
        assertEquals(114, myPlayer.getHealth(), "Health should be fully restored on level up.");
    }

    @Test
    @DisplayName("Speed Boost")
    void testSpeedBoost() {
        assertEquals(3, myPlayer.getMoveSpeed(), "Initial speed should be 3.");
        assertFalse(myPlayer.isSpeedBoostActive(), "Speed boost should not be active initially.");

        myPlayer.setSpeedBoost(true, 2.0, 10);
        assertTrue(myPlayer.isSpeedBoostActive(), "Speed boost should be active.");
        assertEquals(6, myPlayer.getMoveSpeed(), "Speed should be doubled.");

        myPlayer.tickSpeedBoost();
        assertTrue(myPlayer.isSpeedBoostActive());
        assertEquals(6, myPlayer.getMoveSpeed());

        for (int i = 0; i < 9; i++) {
            myPlayer.tickSpeedBoost();
        }
        assertFalse(myPlayer.isSpeedBoostActive(), "Speed boost should be inactive after duration expires.");
        assertEquals(3, myPlayer.getMoveSpeed(), "Speed should return to base speed.");
    }

    @Test
    @DisplayName("Slowed Effect")
    void testSlowed() {
        assertEquals(3, myPlayer.getMoveSpeed(), "Initial speed should be 3.");
        assertFalse(myPlayer.isSlowed(), "Slowed effect should not be active initially.");

        myPlayer.setSlowed(true, 10);
        assertTrue(myPlayer.isSlowed(), "Slowed effect should be active.");
        assertEquals(1, myPlayer.getMoveSpeed(), "Speed should be halved.");

        for (int i = 0; i < 9; i++) {
            myPlayer.tickSlow();
        }
        assertTrue(myPlayer.isSlowed());
        myPlayer.tickSlow();
        assertFalse(myPlayer.isSlowed(), "Slowed effect should be inactive after duration.");
        assertEquals(3, myPlayer.getMoveSpeed(), "Speed should return to base speed.");
    }

    @Test
    @DisplayName("Poisoned Effect (Corrected Logic Test)")
    void testPoisonedCorrectedLogic() {
        assertFalse(myPlayer.isPoisoned(), "Poisoned effect should not be active initially.");
        int myInitialHealth = myPlayer.getHealth();

        myPlayer.setPoisoned(true, 200);
        assertTrue(myPlayer.isPoisoned(), "Poisoned effect should be active.");

        for (int i = 0; i < 10; i++) {
            myPlayer.tickPoisoned();
        }
        assertEquals(myInitialHealth - 10, myPlayer.getHealth(), "Health should decrease by 10 after first damage window.");

        for (int i = 0; i < 90; i++) {
            myPlayer.tickPoisoned();
        }
        assertEquals(myInitialHealth - 10, myPlayer.getHealth(), "Health should not change between damage phases.");

        for (int i = 0; i < 10; i++) {
            myPlayer.tickPoisoned();
        }
        assertEquals(myInitialHealth - 20, myPlayer.getHealth(), "Health should decrease by another 10 after second damage window.");

        for (int i = 0; i < 90; i++) {
            myPlayer.tickPoisoned();
        }

        assertFalse(myPlayer.isPoisoned(), "Poisoned effect should be inactive after duration.");
    }

    @Test
    @DisplayName("Vision Boost")
    void testVisionBoost() {
        assertEquals(6, myPlayer.getVisionRange(), "Initial vision range should be 6.");
        assertFalse(myPlayer.isVisionBoostActive(), "Vision boost should not be active initially.");

        myPlayer.setVisionBoost(true, 2.0, 10);
        assertTrue(myPlayer.isVisionBoostActive(), "Vision boost should be active.");
        assertEquals(12, myPlayer.getVisionRange(), "Vision range should be doubled.");

        for (int i = 0; i < 10; i++) {
            myPlayer.tickVisionBoost();
        }
        assertFalse(myPlayer.isVisionBoostActive(), "Vision boost should be inactive after duration.");
        assertEquals(6, myPlayer.getVisionRange(), "Vision range should return to base.");
    }

    @Test
    @DisplayName("Blinded Effect")
    void testBlinded() {
        assertEquals(6, myPlayer.getVisionRange(), "Initial vision range should be 6.");
        assertFalse(myPlayer.isBlinded(), "Blinded effect should not be active initially.");

        myPlayer.setBlinded(true, 10);
        assertTrue(myPlayer.isBlinded(), "Blinded effect should be active.");
        assertEquals(3, myPlayer.getVisionRange(), "Vision range should be halved.");

        for (int i = 0; i < 10; i++) {
            myPlayer.tickBlind();
        }
        assertFalse(myPlayer.isBlinded(), "Blinded effect should be inactive after duration.");
        assertEquals(6, myPlayer.getVisionRange(), "Vision range should return to base.");
    }
}