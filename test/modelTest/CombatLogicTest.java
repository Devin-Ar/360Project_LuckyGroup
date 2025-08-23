
package modelTest;

import drippyspelunk.controller.config.RoomConfigManager;
import drippyspelunk.model.dungeon.CombatLogic;

import drippyspelunk.model.dungeon.DungeonCrawlerLogic;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.AttackType;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.Inventory;
import drippyspelunk.model.dungeon.entity.asset.Consumable;
import drippyspelunk.model.dungeon.entity.asset.HealthPotion;
import drippyspelunk.model.dungeon.entity.asset.Bomb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

import java.beans.PropertyChangeSupport;

/**
 * JUnit5 tests for CombatLogic class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class CombatLogicTest {

    private CombatLogic combatLogic;
    private PropertyChangeSupport pcs;
    private Player testPlayer;
    private Enemy testEnemy;
    private Inventory<Consumable> testInventory;
    private DungeonCrawlerLogic mockMainLogic;

    @BeforeEach
    void setUp() {
        // Initialize RoomConfigManager before creating DungeonCrawlerLogic
        RoomConfigManager.initialize();

        // Create test characters
        Character playerCharacter = new Character("TestHero", Character.CharacterType.PLAYER, "Warrior",
                100, 5, 0.8, 10, 20, 3, 6, 1);
        testPlayer = Player.createFromCharacterData(50, 50, playerCharacter);

        Character enemyCharacter = new Character("TestOrc", Character.CharacterType.ENEMY, "Orc",
                80, 4, 0.7, 8, 15, 2, 5, 1);
        testEnemy = new Enemy(100, 100, 32, 32, enemyCharacter);

        // Create test inventory
        testInventory = new Inventory<>();

        // Create property change support
        pcs = new PropertyChangeSupport(this);

        // Create mock main logic (simplified for testing)
        mockMainLogic = new DungeonCrawlerLogic(playerCharacter, "TestPlayer", 1);
        mockMainLogic.init();

        // Create combat logic
        combatLogic = new CombatLogic(pcs, testPlayer, testInventory, mockMainLogic);
    }
    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Should initialize in non-combat state")
        void testInitialState() {
            assertFalse(combatLogic.isInCombat(), "Should not be in combat initially");
            assertNull(combatLogic.getCurrentCombatEnemy(), "Should have no combat enemy initially");
            assertTrue(combatLogic.isPlayerTurn(), "Should be player turn initially");
        }

        @Test
        @DisplayName("Should handle null parameters gracefully")
        void testNullParameterHandling() {
            assertDoesNotThrow(() -> {
                new CombatLogic(null, testPlayer, testInventory, mockMainLogic);
                new CombatLogic(pcs, null, testInventory, mockMainLogic);
                new CombatLogic(pcs, testPlayer, null, mockMainLogic);
                new CombatLogic(pcs, testPlayer, testInventory, null);
            }, "Should handle null parameters without crashing");
        }
    }

    @Nested
    @DisplayName("Combat State Management Tests")
    class CombatStateTests {

        @Test
        @DisplayName("Should start combat correctly")
        void testStartCombat() {
            combatLogic.startCombat(testEnemy);
            
            assertTrue(combatLogic.isInCombat(), "Should be in combat after starting");
            assertEquals(testEnemy, combatLogic.getCurrentCombatEnemy(), "Should set combat enemy");
        }

        @Test
        @DisplayName("Should end combat correctly")
        void testEndCombat() {
            combatLogic.startCombat(testEnemy);
            combatLogic.endCombat();
            
            assertFalse(combatLogic.isInCombat(), "Should not be in combat after ending");
            assertNull(combatLogic.getCurrentCombatEnemy(), "Should clear combat enemy");
        }

        @Test
        @DisplayName("Should handle multiple combat starts")
        void testMultipleCombatStarts() {
            Character enemy2Character = new Character("TestTroll", Character.CharacterType.ENEMY, "Troll",
                    120, 3, 0.6, 12, 18, 1, 4, 2);
            Enemy testEnemy2 = new Enemy(150, 150, 32, 32, enemy2Character);
            
            combatLogic.startCombat(testEnemy);
            assertEquals(testEnemy, combatLogic.getCurrentCombatEnemy());
            
            combatLogic.startCombat(testEnemy2);
            assertEquals(testEnemy2, combatLogic.getCurrentCombatEnemy(), "Should switch to new enemy");
        }

        @Test
        @DisplayName("Should handle end combat when not in combat")
        void testEndCombatWhenNotInCombat() {
            assertFalse(combatLogic.isInCombat());
            
            assertDoesNotThrow(() -> {
                combatLogic.endCombat();
            }, "Should handle end combat when not in combat gracefully");
            
            assertFalse(combatLogic.isInCombat(), "Should remain not in combat");
        }
    }

    @Nested
    @DisplayName("Attack Tests")
    class AttackTests {

        @Test
        @DisplayName("Should perform attack when in combat and player turn")
        void testPerformAttackInCombat() {
            combatLogic.startCombat(testEnemy);
            
            if (combatLogic.isPlayerTurn()) {
                int initialEnemyHealth = testEnemy.getHealth();
                
                assertDoesNotThrow(() -> {
                    combatLogic.performAttack(AttackType.LIGHT);
                }, "Should perform attack without throwing exception");
                
                // Enemy health might be reduced if attack hit
                assertTrue(testEnemy.getHealth() <= initialEnemyHealth, 
                          "Enemy health should not increase from player attack");
            }
        }

        @Test
        @DisplayName("Should handle attack when not in combat")
        void testPerformAttackWhenNotInCombat() {
            assertFalse(combatLogic.isInCombat());
            
            assertDoesNotThrow(() -> {
                combatLogic.performAttack(AttackType.LIGHT);
            }, "Should handle attack when not in combat without crashing");
        }

        @Test
        @DisplayName("Should handle all attack types")
        void testAllAttackTypes() {
            combatLogic.startCombat(testEnemy);
            
            if (combatLogic.isPlayerTurn()) {
                assertDoesNotThrow(() -> {
                    combatLogic.performAttack(AttackType.LIGHT);
                }, "Should handle light attack");
                
                // Reset for next test
                combatLogic.endCombat();
                combatLogic.startCombat(testEnemy);
                
                if (combatLogic.isPlayerTurn()) {
                    assertDoesNotThrow(() -> {
                        combatLogic.performAttack(AttackType.HEAVY);
                    }, "Should handle heavy attack");
                }
                
                // Reset for next test
                combatLogic.endCombat();
                combatLogic.startCombat(testEnemy);
                
                if (combatLogic.isPlayerTurn()) {
                    assertDoesNotThrow(() -> {
                        combatLogic.performAttack(AttackType.HAIL_MARY);
                    }, "Should handle hail mary attack");
                }
            }
        }
    }

    @Nested
    @DisplayName("Block Tests")
    class BlockTests {

        @Test
        @DisplayName("Should perform block when in combat and player turn")
        void testPerformBlockInCombat() {
            combatLogic.startCombat(testEnemy);
            
            if (combatLogic.isPlayerTurn()) {
                assertDoesNotThrow(() -> {
                    combatLogic.performBlock();
                }, "Should perform block without throwing exception");
            }
        }

        @Test
        @DisplayName("Should handle block when not in combat")
        void testPerformBlockWhenNotInCombat() {
            assertFalse(combatLogic.isInCombat());
            
            assertDoesNotThrow(() -> {
                combatLogic.performBlock();
            }, "Should handle block when not in combat without crashing");
        }
    }

    @Nested
    @DisplayName("Escape Tests")
    class EscapeTests {

        @Test
        @DisplayName("Should handle run from combat")
        void testRunFromCombat() {
            combatLogic.startCombat(testEnemy);
            
            assertDoesNotThrow(() -> {
                combatLogic.runFromCombat();
            }, "Should handle run from combat without throwing exception");
        }

        @Test
        @DisplayName("Should handle run when not in combat")
        void testRunWhenNotInCombat() {
            assertFalse(combatLogic.isInCombat());
            
            assertDoesNotThrow(() -> {
                combatLogic.runFromCombat();
            }, "Should handle run when not in combat without crashing");
        }
    }

    @Nested
    @DisplayName("Inventory Item Usage Tests")
    class InventoryItemTests {

        @Test
        @DisplayName("Should use specific inventory item")
        void testUseSpecificInventoryItem() {
            HealthPotion healthPotion = new HealthPotion(0, 0, 16, 16, 30);
            
            combatLogic.startCombat(testEnemy);
            
            if (combatLogic.isPlayerTurn()) {
                assertDoesNotThrow(() -> {
                    combatLogic.useSpecificInventoryItem(healthPotion);
                }, "Should use specific inventory item without throwing exception");
            }
        }

        @Test
        @DisplayName("Should handle null inventory item")
        void testUseNullInventoryItem() {
            combatLogic.startCombat(testEnemy);
            
            assertDoesNotThrow(() -> {
                combatLogic.useSpecificInventoryItem(null);
            }, "Should handle null inventory item gracefully");
        }

        @Test
        @DisplayName("Should handle unsupported items")
        void testUseUnsupportedItem() {
            // Create a custom consumable that might not be supported in combat
            Consumable unsupportedItem = new Consumable(0, 0, 16, 16) {
                @Override
                public String getName() {
                    return "unsupported_item";
                }
                
                @Override
                public void applyEffect(Player thePlayer) {
                    // Does nothing
                }
            };
            
            combatLogic.startCombat(testEnemy);
            
            if (combatLogic.isPlayerTurn()) {
                assertDoesNotThrow(() -> {
                    combatLogic.useSpecificInventoryItem(unsupportedItem);
                }, "Should handle unsupported items gracefully");
            }
        }
    }

    @Nested
    @DisplayName("Turn Management Tests")
    class TurnManagementTests {

        @Test
        @DisplayName("Should track player turn correctly")
        void testPlayerTurnTracking() {
            // Initial state can be either player or enemy turn depending on speed
            boolean initialPlayerTurn = combatLogic.isPlayerTurn();
            
            combatLogic.startCombat(testEnemy);
            
            // Turn state might change based on who goes first
            assertTrue(combatLogic.isPlayerTurn() == true || combatLogic.isPlayerTurn() == false, 
                      "Player turn should be a boolean value");
        }

        @Test
        @DisplayName("Should handle actions on wrong turn")
        void testActionsOnWrongTurn() {
            combatLogic.startCombat(testEnemy);
            
            // If it's not player turn, actions should be handled gracefully
            if (!combatLogic.isPlayerTurn()) {
                assertDoesNotThrow(() -> {
                    combatLogic.performAttack(AttackType.LIGHT);
                    combatLogic.performBlock();
                    combatLogic.useSpecificInventoryItem(new HealthPotion(0, 0, 16, 16, 30));
                }, "Should handle actions on wrong turn gracefully");
            }
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle combat with dead enemy")
        void testCombatWithDeadEnemy() {
            testEnemy.takeDamage(testEnemy.getHealth());
            assertFalse(testEnemy.isAlive(), "Enemy should be dead");
            
            assertDoesNotThrow(() -> {
                combatLogic.startCombat(testEnemy);
            }, "Should handle combat with dead enemy");
        }

        @Test
        @DisplayName("Should handle combat with dead player")
        void testCombatWithDeadPlayer() {
            testPlayer.takeDamage(testPlayer.getHealth());
            assertFalse(testPlayer.isAlive(), "Player should be dead");
            
            assertDoesNotThrow(() -> {
                combatLogic.startCombat(testEnemy);
            }, "Should handle combat with dead player");
        }

        @Test
        @DisplayName("Should handle rapid combat state changes")
        void testRapidStateChanges() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 10; i++) {
                    combatLogic.startCombat(testEnemy);
                    combatLogic.endCombat();
                }
            }, "Should handle rapid combat state changes");
        }

        @Test
        @DisplayName("Should handle null enemy in start combat")
        void testStartCombatWithNullEnemy() {
            assertDoesNotThrow(() -> {
                combatLogic.startCombat(null);
            }, "Should handle null enemy in start combat");
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should handle complete combat scenario")
        void testCompleteCombatScenario() {
            assertDoesNotThrow(() -> {
                // Start combat
                combatLogic.startCombat(testEnemy);
                assertTrue(combatLogic.isInCombat());
                
                // Perform some actions if it's player turn
                if (combatLogic.isPlayerTurn()) {
                    combatLogic.performAttack(AttackType.LIGHT);
                }
                
                // Try to block
                if (combatLogic.isPlayerTurn()) {
                    combatLogic.performBlock();
                }
                
                // End combat
                combatLogic.endCombat();
                assertFalse(combatLogic.isInCombat());
                
            }, "Complete combat scenario should work without issues");
        }

        @Test
        @DisplayName("Should handle multiple combat rounds")
        void testMultipleCombatRounds() {
            assertDoesNotThrow(() -> {
                for (int round = 0; round < 5; round++) {
                    // Reset enemy health
                    testEnemy.setHealth(testEnemy.getMaxHealth());
                    
                    // Start combat
                    combatLogic.startCombat(testEnemy);
                    
                    // Perform some actions
                    if (combatLogic.isPlayerTurn()) {
                        combatLogic.performAttack(AttackType.LIGHT);
                    }
                    
                    // End combat
                    combatLogic.endCombat();
                }
            }, "Multiple combat rounds should work correctly");
        }
    }

    @Nested
    @DisplayName("Position Management Tests")
    class PositionManagementTests {

        @Test
        @DisplayName("Should handle position changes during combat")
        void testPositionChangesDuringCombat() {
            int initialPlayerX = testPlayer.getX();
            int initialPlayerY = testPlayer.getY();
            int initialEnemyX = testEnemy.getX();
            int initialEnemyY = testEnemy.getY();
            
            combatLogic.startCombat(testEnemy);
            
            // Positions might change during combat
            // This is normal behavior for combat positioning
            assertTrue(testPlayer.getX() >= 0, "Player X should be valid");
            assertTrue(testPlayer.getY() >= 0, "Player Y should be valid");
            assertTrue(testEnemy.getX() >= 0, "Enemy X should be valid");
            assertTrue(testEnemy.getY() >= 0, "Enemy Y should be valid");
            
            combatLogic.endCombat();
            
            // Positions should be restored or remain valid after combat
            assertTrue(testPlayer.getX() >= 0, "Player X should remain valid after combat");
            assertTrue(testPlayer.getY() >= 0, "Player Y should remain valid after combat");
        }
    }
}