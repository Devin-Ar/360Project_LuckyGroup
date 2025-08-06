package drippyspelunk.model.dungeon.combat;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;

import java.util.Random;

/**
 * Manages combat mechanics including damage calculation, hit chances, and blocking.
 * Now uses database-driven enemy stats for more dynamic combat.
 *
 * @author David Norman
 * @version 1.1
 */
public class CombatManager {

    private static final Random random = new Random();

    private int blockUseCount = 0;
    private static final int INITIAL_BLOCK_CHANCE = 90;
    private static final int MIN_BLOCK_CHANCE = 30;
    private static final int BLOCK_CHANCE_REDUCTION = 20;

    public static class CombatResult {
        public final boolean hit;
        public final int damage;
        public final String message;

        public CombatResult(boolean hit, int damage, String message) {
            this.hit = hit;
            this.damage = damage;
            this.message = message;
        }
    }

    /**
     * Performs a player attack on an enemy.
     */
    public CombatResult performPlayerAttack(AttackType attackType, Enemy target) {
        // Calculate hit chance
        int hitChance = random.nextInt(attackType.getMaxHitChance() - attackType.getMyMinHitChance() + 1)
                + attackType.getMyMinHitChance();

        boolean hits = random.nextInt(100) < hitChance;

        if (hits) {
            // Calculate damage
            int damage = random.nextInt(attackType.getMyMaxDamage() - attackType.getMyMinDamage() + 1)
                    + attackType.getMyMinDamage();

            // Apply damage
            target.takeDamage(damage);

            String message = String.format("%s hits %s for %d damage!",
                    attackType.getMyName(), target.getName(), damage);

            if (!target.isAlive()) {
                message += " " + target.getName() + " is defeated!";
            }

            return new CombatResult(true, damage, message);
        } else {
            String message = String.format("%s missed!", attackType.getMyName());
            return new CombatResult(false, 0, message);
        }
    }

    /**
     * Performs an enemy attack on the player using database-driven stats.
     */
    public CombatResult performEnemyAttack(Enemy attacker, Player target) {
        // Use enemy's database stats for hit chance (convert to percentage)
        int enemyHitChance = (int) (attacker.getHitChance() * 100);
        boolean hits = random.nextInt(100) < enemyHitChance;

        if (hits) {
            // Use enemy's database damage range
            int minDamage = attacker.getMinDamage();
            int maxDamage = attacker.getMaxDamage();
            int damage = random.nextInt(maxDamage - minDamage + 1) + minDamage;

            target.takeDamage(damage);

            String message = String.format("%s (%s) attacks for %d damage!",
                    attacker.getName(), attacker.getCharacterClass(), damage);

            if (!target.isAlive()) {
                message += " You have been defeated!";
            }

            return new CombatResult(true, damage, message);
        } else {
            return new CombatResult(false, 0, attacker.getName() + " missed!");
        }
    }

    /**
     * Attempts to block an incoming attack.
     * Block chance decreases with each use.
     */
    public boolean attemptBlock() {
        int blockChance = calculateCurrentBlockChance();
        boolean blocked = random.nextInt(100) < blockChance;

        if (blocked) {
            blockUseCount++;
        }

        return blocked;
    }

    /**
     * Performs a blocked enemy attack (reduced damage).
     */
    public CombatResult performBlockedEnemyAttack(Enemy attacker, Player target) {
        // Enemy still needs to hit even when blocked
        int enemyHitChance = (int) (attacker.getHitChance() * 100);
        boolean hits = random.nextInt(100) < enemyHitChance;

        if (hits) {
            // Blocked attacks do reduced damage (25% of normal)
            int minDamage = Math.max(1, attacker.getMinDamage() / 4);
            int maxDamage = Math.max(2, attacker.getMaxDamage() / 4);
            int damage = random.nextInt(maxDamage - minDamage + 1) + minDamage;

            target.takeDamage(damage);

            String message = String.format("You blocked %s's attack! Only took %d damage.",
                    attacker.getName(), damage);

            return new CombatResult(true, damage, message);
        } else {
            return new CombatResult(false, 0, "You blocked " + attacker.getName() + "'s missed attack!");
        }
    }

    /**
     * Calculates experience points gained from defeating an enemy.
     */
    public int calculateExperienceGain(Enemy defeatedEnemy) {
        // Base XP based on enemy level and max health
        int baseXP = defeatedEnemy.getLevel() * 10;
        int healthBonus = defeatedEnemy.getMaxHealth() / 10;
        return baseXP + healthBonus;
    }

    /**
     * Gets the current block chance percentage.
     */
    public int getCurrentBlockChance() {
        return calculateCurrentBlockChance();
    }

    private int calculateCurrentBlockChance() {
        if (blockUseCount == 0) {
            return INITIAL_BLOCK_CHANCE;
        }

        int currentChance = INITIAL_BLOCK_CHANCE - (blockUseCount * BLOCK_CHANCE_REDUCTION);
        return Math.max(currentChance, MIN_BLOCK_CHANCE);
    }

    /**
     * Resets combat state for a new battle.
     */
    public void resetCombat() {
        blockUseCount = 0;
    }

    /**
     * Uses a health potion on the player.
     */
    public CombatResult useHealthPotion(Player player) {
        int healAmount = 30; // Standard heal amount
        int oldHealth = player.getHealth();
        player.heal(healAmount);
        int actualHeal = player.getHealth() - oldHealth;

        String message = String.format("Used Health Potion! Healed %d HP.", actualHeal);
        return new CombatResult(true, actualHeal, message);
    }

    /**
     * Determines if the player can run from combat based on enemy stats.
     */
    public boolean canRunFromCombat(Enemy enemy) {
        // Higher level enemies are harder to run from
        int escapeChance = Math.max(30, 80 - (enemy.getLevel() * 10));
        return random.nextInt(100) < escapeChance;
    }
}