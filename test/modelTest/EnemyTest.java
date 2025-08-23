package modelTest;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character.CharacterType;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Enemy Unit Tests")
public class EnemyTest {

    private static final int START_X = 50;
    private static final int START_Y = 50;
    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;
    private Character myTestCharacterData;

    @BeforeEach
    void setUp() {
        myTestCharacterData = new Character("Goblin", CharacterType.ENEMY, "Goblin",
                80, 5, 0.6, 8, 15, 3, 4, 1);
    }

    @Test
    @DisplayName("Constructor from Character object")
    void testConstructorFromCharacter() {
        Enemy myEnemy = new Enemy(START_X, START_Y, WIDTH, HEIGHT, myTestCharacterData);

        assertNotNull(myEnemy);
        assertEquals("Goblin", myEnemy.getName(), "Name should match Character data.");
        assertEquals(80, myEnemy.getHealth(), "Health should be set from Character data.");
        assertEquals(80, myEnemy.getMaxHealth(), "Max health should be set from Character data.");
        assertEquals(3, myEnemy.getSpeed(), "Speed should be set from Character data.");
        assertEquals(8, myEnemy.getMinDamage(), "Min damage should be set from Character data.");
        assertEquals(15, myEnemy.getMaxDamage(), "Max damage should be set from Character data.");
        assertEquals(0.6, myEnemy.getHitChance(), 0.001, "Hit chance should be set from Character data.");
        assertEquals(1, myEnemy.getLevel(), "Level should be set from Character data.");
        assertEquals("goblin", myEnemy.getCharacterClass(), "Character class should be lowercase.");
    }

    @Test
    @DisplayName("Health and Damage Operations")
    void testHealthOperations() {
        Enemy myEnemy = new Enemy(START_X, START_Y, WIDTH, HEIGHT, myTestCharacterData);

        myEnemy.takeDamage(20);
        assertEquals(60, myEnemy.getHealth(), "Health should decrease after taking damage.");
        assertTrue(myEnemy.isAlive(), "Enemy should be alive.");

        myEnemy.heal(10);
        assertEquals(70, myEnemy.getHealth(), "Health should increase after healing.");

        myEnemy.takeDamage(100);
        assertEquals(0, myEnemy.getHealth(), "Health should not go below zero.");
        assertFalse(myEnemy.isAlive(), "Enemy should not be alive when health is zero.");
    }

    @Test
    @DisplayName("Poison Effect and Duration (Corrected Test)")
    void testPoisonEffectAndDuration() {
        Enemy myEnemy = new Enemy(START_X, START_Y, WIDTH, HEIGHT, myTestCharacterData);

        assertFalse(myEnemy.isPoisoned(), "Enemy should not be poisoned initially.");

        myEnemy.setPoisoned(true);
        assertTrue(myEnemy.isPoisoned(), "Enemy should be poisoned after setting.");

        for (int i = 0; i < 4; i++) {
            myEnemy.isPoisoned();
        }

        assertFalse(myEnemy.isPoisoned(), "Enemy should not be poisoned after the 5th call.");
    }

    @Test
    @DisplayName("State Change")
    void testStateChange() {
        Enemy myEnemy = new Enemy(START_X, START_Y, WIDTH, HEIGHT, myTestCharacterData);

        assertEquals(Enemy.EnemyState.STANDING_SOUTH, myEnemy.getCurrentState(), "Default state should be STANDING_SOUTH.");

        myEnemy.setCurrentState(Enemy.EnemyState.WALKING_NORTH);
        assertEquals(Enemy.EnemyState.WALKING_NORTH, myEnemy.getCurrentState(), "State should be changed to WALKING_NORTH.");
    }

    @Test
    @DisplayName("toString() method")
    void testToString() {
        Enemy myEnemy = new Enemy(START_X, START_Y, WIDTH, HEIGHT, myTestCharacterData);
        String myExpectedString = "Enemy{name='Goblin', class='goblin', level=1, hp=80/80}";
        assertEquals(myExpectedString, myEnemy.toString(), "toString() should return the correct formatted string.");
    }
}