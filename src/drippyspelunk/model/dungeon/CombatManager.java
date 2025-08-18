package drippyspelunk.model.dungeon;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.model.dungeon.DungeonCrawlerLogic.AttackType;

import java.util.Random;

/**
 * Manages combat mechanics including damage calculation, hit chances, and blocking.
 * Now uses database-driven enemy stats for more dynamic combat.
 *
 * @author David Norman
 * @author Devin Arroyo
 * @version 1.5
 */
public class CombatManager {

    private static final Random myRandom = new Random();

    private int myBlockUseCount = 0;
    private static final int INITIAL_BLOCK_CHANCE = 90;
    private static final int MIN_BLOCK_CHANCE = 30;
    private static final int BLOCK_CHANCE_REDUCTION = 20;

    public static class CombatResult {
        public final boolean myHit;
        public final int myDamage;
        public final String myMessage;
        public final boolean myIsClassAttackMiss;

        public CombatResult(boolean theHit, int theDamage, String theMessage) {
            myHit = theHit;
            myDamage = theDamage;
            myMessage = theMessage;
            myIsClassAttackMiss = false;
        }

        public CombatResult(boolean theHit, int theDamage, String theMessage, boolean theIsClassAttackMiss) {
            myHit = theHit;
            myDamage = theDamage;
            myMessage = theMessage;
            myIsClassAttackMiss = theIsClassAttackMiss;
        }
    }

    /**
     * Performs a player attack on an enemy.
     */
    public CombatResult performPlayerAttack(AttackType theAttackType, Enemy theTarget, Player thePlayer) {
        int hitChance;
        int minDamage;
        int maxDamage;

        if (theAttackType == AttackType.CLASS_ATTACK) {
            // Use player's database stats for class attack
            hitChance = (int) (thePlayer.getBaseHitChance() * 100);
            minDamage = thePlayer.getBaseMinDamage();
            maxDamage = thePlayer.getBaseMaxDamage();
        } else {
            // Use attack type's predefined stats
            hitChance = myRandom.nextInt(theAttackType.getMaxHitChance() - theAttackType.getMyMinHitChance() + 1)
                    + theAttackType.getMyMinHitChance();
            minDamage = theAttackType.getMyMinDamage();
            maxDamage = theAttackType.getMyMaxDamage();
        }

        boolean hits = myRandom.nextInt(100) < hitChance;

        if (hits) {
            // Calculate damage
            int damage = myRandom.nextInt(maxDamage - minDamage + 1) + minDamage;

            // Apply damage
            theTarget.takeDamage(damage);

            String attackName = theAttackType == AttackType.CLASS_ATTACK ?
                    thePlayer.getCharacterClass() + " Attack" : theAttackType.getMyName();

            String message = String.format("%s hits %s for %d damage!",
                    attackName, theTarget.getName(), damage);

            if (!theTarget.isAlive()) {
                message += " " + theTarget.getName() + " is defeated!";
            }

            return new CombatResult(true, damage, message);
        } else {
            String attackName = theAttackType == AttackType.CLASS_ATTACK ?
                    thePlayer.getCharacterClass() + " Attack" : theAttackType.getMyName();
            String message = String.format("%s missed!", attackName);

            // Create special result for class attack misses to trigger popup
            if (theAttackType == AttackType.CLASS_ATTACK) {
                return new CombatResult(false, 0, message, true); // true indicates class attack miss
            }

            return new CombatResult(false, 0, message);
        }
    }

    /**
     * Performs an enemy attack on the player using database-driven stats.
     */
    public CombatResult performEnemyAttack(Enemy theAttacker, Player theTarget) {
        // Use enemy's database stats for hit chance (convert to percentage)
        int enemyHitChance = (int) (theAttacker.getHitChance() * 100);
        boolean hits = myRandom.nextInt(100) < enemyHitChance;

        if (hits) {
            // Use enemy's database damage range
            int minDamage = theAttacker.getMinDamage();
            int maxDamage = theAttacker.getMaxDamage();
            int damage = myRandom.nextInt(maxDamage - minDamage + 1) + minDamage;

            theTarget.takeDamage(damage);

            String message = String.format("%s attacks for %d damage!",
                    theAttacker.getName(), damage);

            if (!theTarget.isAlive()) {
                message += " You have been defeated!";
            }

            return new CombatResult(true, damage, message);
        } else {
            return new CombatResult(false, 0, theAttacker.getName() + " missed!");
        }
    }

    /**
     * Attempts to block an incoming attack.
     * Block chance decreases with each use.
     */
    public boolean attemptBlock() {
        int blockChance = calculateCurrentBlockChance();
        boolean blocked = myRandom.nextInt(100) < blockChance;

        if (blocked) {
            myBlockUseCount++;
        }

        return blocked;
    }

    /**
     * Performs a blocked enemy attack (reduced damage).
     */
    public CombatResult performBlockedEnemyAttack(Enemy theAttacker, Player theTarget) {
        // Enemy still needs to hit even when blocked
        int enemyHitChance = (int) (theAttacker.getHitChance() * 100);
        boolean hits = myRandom.nextInt(100) < enemyHitChance;

        if (hits) {
            // Blocked attacks do reduced damage (25% of normal)
            int minDamage = Math.max(1, theAttacker.getMinDamage() / 4);
            int maxDamage = Math.max(2, theAttacker.getMaxDamage() / 4);
            int damage = myRandom.nextInt(maxDamage - minDamage + 1) + minDamage;

            theTarget.takeDamage(damage);

            String message = String.format("You blocked %s's attack! Only took %d damage.",
                    theAttacker.getName(), damage);

            return new CombatResult(true, damage, message);
        } else {
            return new CombatResult(false, 0, "You blocked " + theAttacker.getName() + "'s missed attack!");
        }
    }

    /**
     * Calculates experience points gained from defeating an enemy.
     */
    public int calculateExperienceGain(Enemy theDefeatedEnemy) {
        // Base XP based on enemy level and max health
        int baseXP = theDefeatedEnemy.getLevel() * 10;
        int healthBonus = theDefeatedEnemy.getMaxHealth() / 10;
        return baseXP + healthBonus;
    }

    /**
     * Gets the current block chance percentage.
     */
    public int getCurrentBlockChance() {
        return calculateCurrentBlockChance();
    }

    private int calculateCurrentBlockChance() {
        if (myBlockUseCount == 0) {
            return INITIAL_BLOCK_CHANCE;
        }

        int currentChance = INITIAL_BLOCK_CHANCE - (myBlockUseCount * BLOCK_CHANCE_REDUCTION);
        return Math.max(currentChance, MIN_BLOCK_CHANCE);
    }

    /**
     * Resets combat state for a new battle.
     */
    public void resetCombat() {
        myBlockUseCount = 0;
    }

    /**
     * Uses a health potion on the player.
     */
    public CombatResult useHealthPotion(Player thePlayer) {
        int healAmount = 30; // Standard heal amount
        int oldHealth = thePlayer.getHealth();
        thePlayer.heal(healAmount);
        int actualHeal = thePlayer.getHealth() - oldHealth;

        String message = String.format("Used Health Potion! Healed %d HP.", actualHeal);
        return new CombatResult(true, actualHeal, message);
    }

    public CombatResult usePoisonPotion(Enemy theEnemy) {
        theEnemy.setPoisoned(true);
        int harmAmount = 10; // Standard Harm amount per turn
        String message = String.format("Used Poison potion! Enemy will take %d HP every turn.", harmAmount);
        return new CombatResult(true, harmAmount, message);
    }

    public CombatResult useBomb(Enemy theEnemy) {
        int harmAmount = 50; // Standard Harm amount
        int oldHealth = theEnemy.getHealth();
        theEnemy.takeDamage(harmAmount);
        int actualHarm =  oldHealth - theEnemy.getHealth();

        String message = String.format("Used Bomb! Enemy took %d HP.", actualHarm);
        return new CombatResult(true, actualHarm, message);
    }

    /**
     * Determines if the player can run from combat based on enemy stats.
     */
    public boolean canRunFromCombat(Enemy theEnemy) {
        // Higher level enemies are harder to run from
        int escapeChance = Math.max(30, 80 - (theEnemy.getLevel() * 10));
        return myRandom.nextInt(100) < escapeChance;
    }
}