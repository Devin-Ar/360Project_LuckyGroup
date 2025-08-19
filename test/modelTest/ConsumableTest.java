package modelTest;

import drippyspelunk.model.dungeon.entity.asset.*;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Consumable Unit Tests")
public class ConsumableTest {

    private static final int START_X = 100;
    private static final int START_Y = 200;
    private Player player;

    @BeforeEach
    void setUp() {
        player = new Player(START_X, START_Y);
    }

    @Test
    @DisplayName("Bomb Consumable Test")
    void testBomb() {
        Bomb bomb = new Bomb(START_X, START_Y, 10, 10);
        assertEquals("bomb_consumable", bomb.getName());
        assertDoesNotThrow(() -> bomb.applyEffect(player), "Applying effect for Bomb should not throw an exception.");
        assertDoesNotThrow(bomb::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Health Potion Test")
    void testHealthPotion() {
        player.takeDamage(50);
        HealthPotion potion = new HealthPotion(START_X, START_Y, 10, 10, 25);
        assertEquals("health_potion", potion.getName());
        assertEquals("Restores 25 health.", potion.getEffectDescription());

        potion.applyEffect(player);
        assertEquals(75, player.getHealth(), "Health should increase by the heal amount.");
        assertDoesNotThrow(potion::update, "update() method should not throw exceptions.");
    }

    @Test
    @DisplayName("Poison Potion Test")
    void testPoisonPotion() {
        PoisonPotion potion = new PoisonPotion(START_X, START_Y, 10, 10, 120);
        assertEquals("poison_potion", potion.getName());
        assertEquals("Player is poisoned for 2 seconds.", potion.getEffectDescription());

        assertFalse(player.isPoisoned());
        potion.applyEffect(player);
        assertTrue(player.isPoisoned(), "Player should be poisoned after applying the effect.");
    }

    @Test
    @DisplayName("Speed Potion Test")
    void testSpeedPotion() {
        SpeedPotion potion = new SpeedPotion(START_X, START_Y, 10, 10, 60, 1.5);
        assertEquals("speed_potion", potion.getName());

        assertFalse(player.isSpeedBoostActive());
        potion.applyEffect(player);
        assertTrue(player.isSpeedBoostActive(), "Player should have a speed boost after applying the effect.");
        assertEquals((int) (3 * 1.5), player.getMoveSpeed(), "Speed should be boosted correctly from base speed.");
    }

    @Test
    @DisplayName("Vision Potion Test")
    void testVisionPotion() {
        VisionPotion potion = new VisionPotion(START_X, START_Y, 10, 10, 60, 2.0);
        assertEquals("vision_potion", potion.getName());

        assertFalse(player.isVisionBoostActive());
        potion.applyEffect(player);
        assertTrue(player.isVisionBoostActive(), "Player should have a vision boost after applying the effect.");
        assertEquals((int) (6 * 2.0), player.getVisionRange(), "Vision should be boosted correctly from base vision.");
    }

    @Test
    @DisplayName("Mystery Potion Test - Health Effect")
    void testMysteryPotionHealth() {
        MysteryPotion potion = new MysteryPotion(START_X, START_Y, 10, 10);
        assertEquals("mystery_potion", potion.getName());
        player.takeDamage(60);

        int initialHealth = player.getHealth();
        boolean healingApplied = false;
        for (int i = 0; i < 1000; i++) {
            potion.applyEffect(player);
            if (player.getHealth() > initialHealth) {
                healingApplied = true;
                break;
            }
        }
        assertTrue(healingApplied, "Mystery Potion should apply a healing effect at some point.");
    }
}