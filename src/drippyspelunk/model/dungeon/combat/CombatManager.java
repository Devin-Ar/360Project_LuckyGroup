package drippyspelunk.model.dungeon.combat;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Player;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;
import drippyspelunk.view.combat.CombatAttackDialog.AttackType;

import java.util.Random;

/**
 * Manages combat mechanics including damage calculation, hit chances, and blocking.
 *
 * @author David Norman
 * @version 1.0
 */
public class CombatManager {

    private static final Random random = new Random();

    private int blockUseCount = 0;
    private static final int INITIAL_BLOCK_CHANCE = 90;
    private static final int MIN_BLOCK_CHANCE = 30;
    private static final int BLOCK_CHANCE_REDUCTION = 20;

    // Enemy attack constants
    private static final int ENEMY_MIN_DAMAGE = 10;
    private static final int ENEMY_MAX_DAMAGE = 25;
    private static final int ENEMY_HIT_CHANCE = 70;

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
     * Performs an enemy attack on the player.
     */
    public CombatResult performEnemyAttack(Enemy attacker, Player target) {
        boolean hits = random.nextInt(100) < ENEMY_HIT_CHANCE;

        if (hits) {
            int damage = random.nextInt(ENEMY_MAX_DAMAGE - ENEMY_MIN_DAMAGE + 1) + ENEMY_MIN_DAMAGE;
            target.takeDamage(damage);

            String message = String.format("%s attacks for %d damage!", attacker.getName(), damage);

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
}