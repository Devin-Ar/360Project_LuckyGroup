package drippyspelunk.model.dungeon.spawning;

import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;

import java.util.*;

/**
 * Manages dynamic enemy spawning using database character templates
 * Spawns enemies based on their biomes with slight randomization.
 *
 * @author David Norman
 * @version 1.1
 */
public class EnemySpawner {

    private final DatabaseManager dbManager;
    private final List<Character> availableEnemies;
    private final Map<String, List<Character>> enemiesByClass;
    private final Map<Integer, List<Character>> enemiesByLevel;
    private final Random random;

    public EnemySpawner() {
        dbManager = DatabaseManager.getInstance();
        availableEnemies = dbManager.getCharactersByType(Character.CharacterType.ENEMY);
        enemiesByClass = new HashMap<>();
        enemiesByLevel = new HashMap<>();
        random = new Random();

        organizeEnemies();

        System.out.println("EnemySpawner initialized with " + availableEnemies.size() + " enemy types");
    }

    private void organizeEnemies() {
        // Organize enemies by class
        for (Character enemy : availableEnemies) {
            enemiesByClass.computeIfAbsent(enemy.getCharacterClass(), k -> new ArrayList<>()).add(enemy);
            enemiesByLevel.computeIfAbsent(enemy.getLevel(), k -> new ArrayList<>()).add(enemy);
        }

        System.out.println("Enemy classes available: " + enemiesByClass.keySet());
        System.out.println("Enemy levels available: " + enemiesByLevel.keySet());
    }

    /**
     * Helper method to add enemies multiple times to increase spawn weight
     */
    private void addEnemiesWithWeight(List<Character> targetList, List<Character> enemiesToAdd, int weight) {
        for (int i = 0; i < weight; i++) {
            targetList.addAll(enemiesToAdd);
        }
    }

    /**
     * Helper method to add enemies by class with specified weight
     */
    private void addEnemiesByClassWithWeight(List<Character> targetList, String className, int weight) {
        List<Character> classEnemies = getEnemiesByClassExact(className);
        if (!classEnemies.isEmpty()) {
            addEnemiesWithWeight(targetList, classEnemies, weight);
        }
    }

    /**
     * Helper method to add enemies by level with specified weight
     */
    private void addEnemiesByLevelWithWeight(List<Character> targetList, int level, int weight) {
        List<Character> levelEnemies = enemiesByLevel.getOrDefault(level, new ArrayList<>());
        if (!levelEnemies.isEmpty()) {
            addEnemiesWithWeight(targetList, levelEnemies, weight);
        }
    }

    /**
     * Helper method to conditionally add variety enemies
     */
    private void addVarietyEnemies(List<Character> targetList, double chance, int level) {
        if (random.nextDouble() < chance) {
            targetList.addAll(enemiesByLevel.getOrDefault(level, new ArrayList<>()));
        }
    }

    /**
     * Spawns a completely random enemy from the database
     */
    public Enemy spawnRandomEnemy(int x, int y, int width, int height) {
        if (availableEnemies.isEmpty()) {
            System.err.println("No enemies available in database!");
            return null;
        }

        Character enemyTemplate = availableEnemies.get(random.nextInt(availableEnemies.size()));
        return new Enemy(x, y, width, height, enemyTemplate);
    }

    /**
     * Spawns an enemy appropriate for the given difficulty level (biome-based)
     */
    public Enemy spawnEnemyByDifficulty(int theX, int theY, int theWidth, int theHeight, int theDifficultyLevel) {
        // NOTE! FROM NOW ON DIFFICULTY LEVEL IS JUST THE VALUE IN THAT GRID CELL. 2 IS EASY ROOMS
        // 13 - THE FIRST PILLAR, 3 - ROOMS ON PATH TO THAT PILLAR, 14-4, 15-5, 16-6 ARE OTHER BIOMES

        List<Character> suitableEnemies = new ArrayList<>();
        double spawnChance = getSpawnChanceForDifficulty(theDifficultyLevel);

        // Check if we should spawn an enemy based on spawn chance
        if (random.nextDouble() > spawnChance) {
            return null; // No enemy spawned
        }

        // Configure enemies based on difficulty level
        switch (theDifficultyLevel) {
            case 2: // Easy rooms
                addEnemiesByLevelWithWeight(suitableEnemies, 1, 1);
                break;

            case 3: // Skeleton Wastelands
                addEnemiesByClassWithWeight(suitableEnemies, "Skeleton", 3);
                addVarietyEnemies(suitableEnemies, 0.2, 1);
                break;

            case 4: // Orc's Bog
                addEnemiesByClassWithWeight(suitableEnemies, "Orc", 3);
                addVarietyEnemies(suitableEnemies, 0.3, 1);
                break;

            case 5: // Goblin Hordes
                addEnemiesByClassWithWeight(suitableEnemies, "Goblin", 4);
                addVarietyEnemies(suitableEnemies, 0.2, 1);
                break;

            case 6: // Dragon's Keep
                addEnemiesByClassWithWeight(suitableEnemies, "Dragon", 2);
                addEnemiesByLevelWithWeight(suitableEnemies, 1, 1);
                addEnemiesByLevelWithWeight(suitableEnemies, 5, 1);
                break;

            case 13: // Skeletons Stronghold (Pillar)
                addEnemiesByClassWithWeight(suitableEnemies, "Skeleton", 4);
                addVarietyEnemies(suitableEnemies, 0.1, 1);
                break;

            case 14: // Orc Bastion (Pillar)
                addEnemiesByClassWithWeight(suitableEnemies, "Orc", 4);
                addVarietyEnemies(suitableEnemies, 0.15, 1);
                break;

            case 15: // Goblin Hoard (Pillar)
                addEnemiesByClassWithWeight(suitableEnemies, "Goblin", 5);
                addVarietyEnemies(suitableEnemies, 0.05, 1);
                break;

            case 16: // Heart of the Dragon's Lair (Final Boss Area)
                addEnemiesByClassWithWeight(suitableEnemies, "Dragon", 3);
                addEnemiesByClassWithWeight(suitableEnemies, "Orc", 1); // Guards
                addEnemiesByLevelWithWeight(suitableEnemies, 1, 1); // Minions
                addEnemiesByLevelWithWeight(suitableEnemies, 5, 1); // High-level enemies
                break;

            default: // Default case for any other room types
                addEnemiesByLevelWithWeight(suitableEnemies, 1, 1);
                break;
        }

        if (suitableEnemies.isEmpty()) {
            System.err.println("No suitable enemies for difficulty " + theDifficultyLevel + ". Using random enemy.");
            return spawnRandomEnemy(theX, theY, theWidth, theHeight);
        }

        Character enemyTemplate = suitableEnemies.get(random.nextInt(suitableEnemies.size()));
        return new Enemy(theX, theY, theWidth, theHeight, enemyTemplate);
    }

    /**
     * Gets the spawn chance for a given difficulty level
     */
    private double getSpawnChanceForDifficulty(int difficultyLevel) {
        switch (difficultyLevel) {
            case 2: return 0.25;  // Easy rooms
            case 3: return 0.7;   // Skeleton wastelands
            case 4: return 0.8;   // Orc's Bog
            case 5: return 0.85;  // Goblin hordes
            case 6: return 0.9;   // Dragon's keep
            case 13: case 14: case 15: return 0.95; // Pillar rooms
            case 16: return 1.0;  // Final boss area
            default: return 0.4;  // Default
        }
    }

    /**
     * Helper method to get enemies by exact class name match
     */
    private List<Character> getEnemiesByClassExact(String className) {
        return enemiesByClass.getOrDefault(className, new ArrayList<>());
    }

    /**
     * Spawns an enemy of a specific class
     */
    public Enemy spawnEnemyByClass(int theX, int theY, int theWidth, int theHeight, String theEnemyClass) {
        List<Character> classEnemies = enemiesByClass.get(theEnemyClass);

        if (classEnemies == null || classEnemies.isEmpty()) {
            System.err.println("No enemies found for class: " + theEnemyClass + ". Available classes: " +
                    String.join(", ", enemiesByClass.keySet()));
            return spawnRandomEnemy(theX, theY, theWidth, theHeight);
        }

        Character enemyTemplate = classEnemies.get(random.nextInt(classEnemies.size()));
        return new Enemy(theX, theY, theWidth, theHeight, enemyTemplate);
    }

    /**
     * Spawns a specific enemy by name
     */
    public Enemy spawnEnemyByName(int theX, int theY, int theWidth, int theHeight, String theEnemyName) {
        Character enemyTemplate = dbManager.getCharacterByName(theEnemyName);

        if (enemyTemplate == null) {
            System.err.println("Enemy not found: " + theEnemyName + ". Using random enemy.");
            return spawnRandomEnemy(theX, theY, theWidth, theHeight);
        }

        return new Enemy(theX, theY, theWidth, theHeight, enemyTemplate);
    }

    /**
     * Spawns multiple enemies for a room based on room difficulty
     */
    public List<Enemy> spawnEnemiesForRoom(int theRoomDifficulty, int theMaxEnemies,
                                           int roomWidth, int roomHeight, int padding) {
        List<Enemy> enemies = new ArrayList<>();

        // Determine number of enemies based on difficulty
        int enemyCount = Math.min(theMaxEnemies, 1 + (theRoomDifficulty / 2));

        for (int i = 0; i < enemyCount; i++) {
            // Random position within room bounds
            int x = padding + random.nextInt(roomWidth - 2 * padding - 32);
            int y = padding + random.nextInt(roomHeight - 2 * padding - 32);

            Enemy enemy = spawnEnemyByDifficulty(x, y, 32, 32, theRoomDifficulty);
            if (enemy != null) {
                enemies.add(enemy);
            }
        }

        return enemies;
    }

    /**
     * Creates a themed encounter (all enemies from same class)
     */
    public List<Enemy> spawnThemedEncounter(int theX, int theY, int theWidth, int theHeight,
                                            String theme, int enemyCount) {
        List<Enemy> enemies = new ArrayList<>();

        for (int i = 0; i < enemyCount; i++) {
            int offsetX = theX + (i * 40); // Spread enemies out
            int offsetY = theY + (random.nextInt(60) - 30); // Random Y variation

            Enemy enemy = spawnEnemyByClass(offsetX, offsetY, theWidth, theHeight, theme);
            if (enemy != null) {
                enemies.add(enemy);
            }
        }

        return enemies;
    }

    /**
     * Gets information about available enemy types
     */
    public void printAvailableEnemies() {
        System.out.println("\n=== Available Enemy Types ===");
        for (Character enemy : availableEnemies) {
            System.out.printf("%s (Level %d %s) - HP:%d, Damage:%d-%d, Speed:%d%n",
                    enemy.getName(), enemy.getLevel(), enemy.getCharacterClass(),
                    enemy.getBaseHP(), enemy.getBaseMinDamage(), enemy.getBaseMaxDamage(),
                    enemy.getMoveSpeed());
        }
    }

    /**
     * Gets all available enemy classes
     */
    public Set<String> getAvailableEnemyClasses() {
        return enemiesByClass.keySet();
    }
}