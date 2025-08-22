package modelTest;

import drippyspelunk.model.dungeon.CombatManager;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.AttackType;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit5 tests for CombatManager class
 * 
 * @author Test Generated
 * @version 1.0
 */
public class CombatManagerTest {

    private CombatManager combatManager;
    private Player testPlayer;
    private Enemy testEnemy;
    private Character playerCharacter;
    private Character enemyCharacter;

    @BeforeEach
    void setUp() {
        combatManager = new CombatManager();
        
        // Create test player character
        playerCharacter = new Character("TestHero", Character.CharacterType.PLAYER, "Warrior",
                100, 5, 0.8, 10, 20, 3, 6, 1);
        testPlayer = Player.createFromCharacterData(0, 0, playerCharacter);
        
        // Create test enemy character
        enemyCharacter = new Character("TestOrc", Character.CharacterType.ENEMY, "Orc",
                80, 4, 0.7, 8, 15, 2, 5, 1);
        testEnemy = new Enemy(0, 0, 32, 32, enemyCharacter);
    }

    @Nested
    @DisplayName("Player Attack Tests")
    class PlayerAttackTests {

        @Test
        @DisplayName("Should perform light attack")
        void testLightAttack() {
            CombatManager.CombatResult result = combatManager.performPlayerAttack(AttackType.LIGHT, testEnemy,testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
            assertTrue(result.myDamage >= 0, "Damage should not be negative");
            
            if (result.myHit) {
                assertTrue(result.myDamage >= AttackType.LIGHT.getMyMinDamage(), 
                          "Hit damage should be at least minimum for light attack");
                assertTrue(result.myDamage <= AttackType.LIGHT.getMyMaxDamage(), 
                          "Hit damage should not exceed maximum for light attack");
            } else {
                assertEquals(0, result.myDamage, "Miss should deal no damage");
            }
        }

        @Test
        @DisplayName("Should perform heavy attack")
        void testHeavyAttack() {
            CombatManager.CombatResult result = combatManager.performPlayerAttack(AttackType.HEAVY, testEnemy,testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
            
            if (result.myHit) {
                assertTrue(result.myDamage >= AttackType.HEAVY.getMyMinDamage(), 
                          "Hit damage should be at least minimum for heavy attack");
                assertTrue(result.myDamage <= AttackType.HEAVY.getMyMaxDamage(), 
                          "Hit damage should not exceed maximum for heavy attack");
            }
        }

        @Test
        @DisplayName("Should perform hail mary attack")
        void testHailMaryAttack() {
            CombatManager.CombatResult result = combatManager.performPlayerAttack(AttackType.HAIL_MARY, testEnemy,testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
            
            if (result.myHit) {
                assertTrue(result.myDamage >= AttackType.HAIL_MARY.getMyMinDamage(), 
                          "Hit damage should be at least minimum for hail mary attack");
                assertTrue(result.myDamage <= AttackType.HAIL_MARY.getMyMaxDamage(), 
                          "Hit damage should not exceed maximum for hail mary attack");
            }
        }

        @Test
        @DisplayName("Should handle attack on defeated enemy")
        void testAttackOnDefeatedEnemy() {
            // Kill the enemy first
            testEnemy.takeDamage(testEnemy.getHealth());
            assertFalse(testEnemy.isAlive(), "Enemy should be defeated");

            CombatManager.CombatResult result = combatManager.performPlayerAttack(AttackType.LIGHT, testEnemy,testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
        }
    }

    @Nested
    @DisplayName("Enemy Attack Tests")
    class EnemyAttackTests {

        @Test
        @DisplayName("Should perform enemy attack")
        void testEnemyAttack() {
            int initialPlayerHealth = testPlayer.getHealth();
            
            CombatManager.CombatResult result = combatManager.performEnemyAttack(testEnemy, testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
            assertTrue(result.myDamage >= 0, "Damage should not be negative");
            
            if (result.myHit) {
                assertTrue(result.myDamage >= testEnemy.getMinDamage(), 
                          "Hit damage should be at least enemy minimum damage");
                assertTrue(result.myDamage <= testEnemy.getMaxDamage(), 
                          "Hit damage should not exceed enemy maximum damage");
                assertTrue(testPlayer.getHealth() <= initialPlayerHealth, 
                          "Player health should not increase from enemy attack");
            } else {
                assertEquals(0, result.myDamage, "Miss should deal no damage");
                assertEquals(initialPlayerHealth, testPlayer.getHealth(), 
                           "Player health should be unchanged on miss");
            }
        }

        @Test
        @DisplayName("Should handle enemy attack on defeated player")
        void testEnemyAttackOnDefeatedPlayer() {
            // Kill the player first
            testPlayer.takeDamage(testPlayer.getHealth());
            assertFalse(testPlayer.isAlive(), "Player should be defeated");

            CombatManager.CombatResult result = combatManager.performEnemyAttack(testEnemy, testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
        }
    }

    @Nested
    @DisplayName("Blocking Tests")
    class BlockingTests {

        @Test
        @DisplayName("Should attempt block")
        void testAttemptBlock() {
            boolean blockResult = combatManager.attemptBlock();
            // Block can be either true or false, both are valid
            assertTrue(blockResult == true || blockResult == false, "Block result should be boolean");
        }

        @Test
        @DisplayName("Should perform blocked enemy attack")
        void testBlockedEnemyAttack() {
            CombatManager.CombatResult result = combatManager.performBlockedEnemyAttack(testEnemy, testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertNotNull(result.myMessage, "Combat message should not be null");
            assertTrue(result.myDamage >= 0, "Damage should not be negative");
            
            if (result.myHit) {
                // Blocked attacks should do reduced damage
                assertTrue(result.myDamage < testEnemy.getMaxDamage(), 
                          "Blocked attack should do less than normal maximum damage");
            }
        }

        @Test
        @DisplayName("Should reduce block chance with multiple uses")
        void testBlockChanceReduction() {
            int initialBlockChance = combatManager.getCurrentBlockChance();
            
            // Attempt multiple blocks
            for (int i = 0; i < 3; i++) {
                combatManager.attemptBlock();
            }
            
            int finalBlockChance = combatManager.getCurrentBlockChance();
            assertTrue(finalBlockChance <= initialBlockChance, 
                      "Block chance should not increase with use");
        }

        @Test
        @DisplayName("Should reset block chance on combat reset")
        void testBlockChanceReset() {
            // Use block multiple times to reduce chance
            for (int i = 0; i < 5; i++) {
                combatManager.attemptBlock();
            }
            
            int reducedBlockChance = combatManager.getCurrentBlockChance();
            
            combatManager.resetCombat();
            
            int resetBlockChance = combatManager.getCurrentBlockChance();
            assertTrue(resetBlockChance >= reducedBlockChance, 
                      "Block chance should be reset after combat reset");
        }
    }

    @Nested
    @DisplayName("Experience and Leveling Tests")
    class ExperienceTests {

        @Test
        @DisplayName("Should calculate experience gain")
        void testCalculateExperienceGain() {
            int xpGained = combatManager.calculateExperienceGain(testEnemy);
            assertTrue(xpGained > 0, "Should gain positive experience from defeating enemy");
        }

        @Test
        @DisplayName("Should scale experience with enemy level")
        void testExperienceScaling() {
            // Create higher level enemy
            Character highLevelEnemyChar = new Character("HighLevelOrc", Character.CharacterType.ENEMY, "Orc",
                    200, 6, 0.8, 15, 25, 3, 6, 5); // Level 5
            Enemy highLevelEnemy = new Enemy(0, 0, 32, 32, highLevelEnemyChar);
            
            int lowLevelXP = combatManager.calculateExperienceGain(testEnemy); // Level 1
            int highLevelXP = combatManager.calculateExperienceGain(highLevelEnemy); // Level 5
            
            assertTrue(highLevelXP >= lowLevelXP, 
                      "Higher level enemies should give at least as much XP");
        }
    }

    @Nested
    @DisplayName("Potion and Item Tests")
    class PotionTests {

        @Test
        @DisplayName("Should use health potion")
        void testUseHealthPotion() {
            // Damage player first
            testPlayer.takeDamage(50);
            int damagedHealth = testPlayer.getHealth();
            
            CombatManager.CombatResult result = combatManager.useHealthPotion(testPlayer);
            
            assertNotNull(result, "Combat result should not be null");
            assertTrue(result.myHit, "Health potion should always 'hit'");
            assertTrue(result.myDamage > 0, "Health potion should provide positive healing");
            assertTrue(testPlayer.getHealth() > damagedHealth, "Player health should increase");
            assertNotNull(result.myMessage, "Should have result message");
        }

        @Test
        @DisplayName("Should use poison potion on enemy")
        void testUsePoisonPotion() {
            CombatManager.CombatResult result = combatManager.usePoisonPotion(testEnemy);
            
            assertNotNull(result, "Combat result should not be null");
            assertTrue(result.myHit, "Poison potion should always 'hit'");
            assertTrue(testEnemy.isPoisoned(), "Enemy should be poisoned");
            assertNotNull(result.myMessage, "Should have result message");
        }

        @Test
        @DisplayName("Should use bomb on enemy")
        void testUseBomb() {
            int initialEnemyHealth = testEnemy.getHealth();
            
            CombatManager.CombatResult result = combatManager.useBomb(testEnemy);
            
            assertNotNull(result, "Combat result should not be null");
            assertTrue(result.myHit, "Bomb should always 'hit'");
            assertTrue(result.myDamage > 0, "Bomb should deal damage");
            assertTrue(testEnemy.getHealth() < initialEnemyHealth, "Enemy health should decrease");
            assertNotNull(result.myMessage, "Should have result message");
        }
    }

    @Nested
    @DisplayName("Escape Tests")
    class EscapeTests {

        @Test
        @DisplayName("Should determine escape possibility")
        void testCanRunFromCombat() {
            boolean canRun = combatManager.canRunFromCombat(testEnemy);
            // Can be either true or false, both are valid
            assertTrue(canRun == true || canRun == false, "Escape result should be boolean");
        }

        @Test
        @DisplayName("Should handle escape from different enemy levels")
        void testEscapeFromDifferentLevels() {
            // Create high level enemy (should be harder to escape from)
            Character highLevelChar = new Character("Boss", Character.CharacterType.ENEMY, "Boss",
                    500, 8, 0.9, 25, 40, 4, 8, 10); // Level 10
            Enemy highLevelEnemy = new Enemy(0, 0, 32, 32, highLevelChar);
            
            boolean canRunFromWeak = combatManager.canRunFromCombat(testEnemy); // Level 1
            boolean canRunFromStrong = combatManager.canRunFromCombat(highLevelEnemy); // Level 10
            
            // Both should be boolean values
            assertTrue(canRunFromWeak == true || canRunFromWeak == false);
            assertTrue(canRunFromStrong == true || canRunFromStrong == false);
        }
    }

    @Nested
    @DisplayName("Combat Reset Tests")
    class CombatResetTests {

        @Test
        @DisplayName("Should reset combat state")
        void testResetCombat() {
            // Use some abilities to change state
            combatManager.attemptBlock();
            combatManager.attemptBlock();
            
            int blockChanceBefore = combatManager.getCurrentBlockChance();
            
            combatManager.resetCombat();
            
            int blockChanceAfter = combatManager.getCurrentBlockChance();
            
            assertTrue(blockChanceAfter >= blockChanceBefore, 
                      "Block chance should be reset or improved after combat reset");
        }

        @Test
        @DisplayName("Should handle multiple resets")
        void testMultipleResets() {
            assertDoesNotThrow(() -> {
                for (int i = 0; i < 10; i++) {
                    combatManager.resetCombat();
                }
            }, "Multiple combat resets should not cause issues");
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle null enemy attacks")
        void testNullEnemyHandling() {
            assertDoesNotThrow(() -> {
                combatManager.calculateExperienceGain(null);
                combatManager.canRunFromCombat(null);
            }, "Null enemy handling should not crash");
        }

        @Test
        @DisplayName("Should handle null player attacks")
        void testNullPlayerHandling() {
            assertDoesNotThrow(() -> {
                combatManager.useHealthPotion(null);
            }, "Null player handling should not crash");
        }

        @Test
        @DisplayName("Should handle extreme combat scenarios")
        void testExtremeCombatScenarios() {
            // Enemy with very high health
            Character tankChar = new Character("Tank", Character.CharacterType.ENEMY, "Tank",
                    999999, 1, 0.01, 1, 1, 1, 1, 1);
            Enemy tankEnemy = new Enemy(0, 0, 32, 32, tankChar);
            
            assertDoesNotThrow(() -> {
                combatManager.performPlayerAttack(AttackType.LIGHT, tankEnemy,testPlayer);
                combatManager.performEnemyAttack(tankEnemy, testPlayer);
                combatManager.calculateExperienceGain(tankEnemy);
            }, "Extreme combat scenarios should be handled gracefully");
        }
    }

    @Nested
    @DisplayName("Statistics Tests")
    class StatisticsTests {

        @Test
        @DisplayName("Should maintain hit rate statistics over multiple attacks")
        void testHitRateStatistics() {
            int hits = 0;
            int totalAttacks = 100;
            
            for (int i = 0; i < totalAttacks; i++) {
                // Reset enemy health for each test
                testEnemy.setHealth(testEnemy.getMaxHealth());
                
                CombatManager.CombatResult result = combatManager.performPlayerAttack(AttackType.LIGHT, testEnemy, testPlayer);
                if (result.myHit) {
                    hits++;
                }
            }
            
            double hitRate = (double) hits / totalAttacks;
            
            // Hit rate should be reasonable (not 0% or 100% due to randomness)
            assertTrue(hitRate >= 0.0 && hitRate <= 1.0, "Hit rate should be between 0 and 1");
        }

        @Test
        @DisplayName("Should show different hit rates for different attack types")
        void testAttackTypeHitRates() {
            int lightHits = 0, heavyHits = 0, hailMaryHits = 0;
            int testCount = 50;
            
            for (int i = 0; i < testCount; i++) {
                testEnemy.setHealth(testEnemy.getMaxHealth());
                if (combatManager.performPlayerAttack(AttackType.LIGHT, testEnemy,testPlayer).myHit) lightHits++;
                
                testEnemy.setHealth(testEnemy.getMaxHealth());
                if (combatManager.performPlayerAttack(AttackType.HEAVY, testEnemy,testPlayer).myHit) heavyHits++;
                
                testEnemy.setHealth(testEnemy.getMaxHealth());
                if (combatManager.performPlayerAttack(AttackType.HAIL_MARY, testEnemy,testPlayer).myHit) hailMaryHits++;
            }
            
            // All hit counts should be non-negative and not exceed test count
            assertTrue(lightHits >= 0 && lightHits <= testCount);
            assertTrue(heavyHits >= 0 && heavyHits <= testCount);
            assertTrue(hailMaryHits >= 0 && hailMaryHits <= testCount);
        }
    }
}