package drippyspelunk.model.dungeon.spawning;

import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;
import drippyspelunk.model.dungeon.entity.dungeoncharacter.Enemy;

import java.util.*;

/**
 * Manages dynamic enemy spawning using database character templates
 *
 * @author David Norman
 * @version 1.0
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

        organizEnemies();

        System.out.println("EnemySpawner initialized with " + availableEnemies.size() + " enemy types");
    }

    private void organizEnemies() {
        // Organize enemies by class
        for (Character enemy : availableEnemies) {
            enemiesByClass.computeIfAbsent(enemy.getCharacterClass(), k -> new ArrayList<>()).add(enemy);
            enemiesByLevel.computeIfAbsent(enemy.getLevel(), k -> new ArrayList<>()).add(enemy);
        }

        System.out.println("Enemy classes available: " + enemiesByClass.keySet());
        System.out.println("Enemy levels available: " + enemiesByLevel.keySet());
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
     * Spawns an enemy appropriate for the given difficulty level
     */
    public Enemy spawnEnemyByDifficulty(int theX, int theY, int theWidth, int theHeight, int theDifficultyLevel) {
        // NOTE! FROM NOW ON DIFFICULTY LEVEL IS JUST THE VALUE IN THAT GRID CELL. 2 IS EASY ROOMS
        // 13 - THE FIRST PILLAR, 3 - ROOMS ON PATH TO THAT PILLAR, 14-4, 15-5, 16-6 ARE OTHER BIOMES
        List<Character> suitableEnemies = new ArrayList<>();
        if (theDifficultyLevel == 2) {
            // Baseline and random monster generation, should be easy, maybe only 25% of rooms get a monster or two
        } else if (theDifficultyLevel == 3) {
            // Biome 3  Skeleton wastelands
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(1, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
        } else if (theDifficultyLevel == 4) {
            // Biome 4  Orc's Bog
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else if (theDifficultyLevel == 5) {
            // Biome 5  Goblin hordes
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else if (theDifficultyLevel == 6) {
            // Biome 6  Dragons keep
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else if (theDifficultyLevel == 13) {
            // Pillar 3  Skeletons Stronghold
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(1, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
        } else if (theDifficultyLevel == 14) {
            // Biome 4  Orc Bastion
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else if (theDifficultyLevel == 15) {
            // Biome 5  Goblin Hoard    HA GET IT!
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else if (theDifficultyLevel == 16) {
            // Biome 6  Heart of the Dragon's Lair  // Should be hardest room
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(2, new ArrayList<>()));
            suitableEnemies.addAll(enemiesByLevel.getOrDefault(3, new ArrayList<>()));
        } else{
            // if there is ever another room? idk why there would be
        }

        if (suitableEnemies.isEmpty()) {
            System.err.println("No suitable enemies for difficulty " + theDifficultyLevel + ". Using random enemy.");
            return spawnRandomEnemy(theX, theY, theWidth, theHeight);
        }

        Character enemyTemplate = suitableEnemies.get(random.nextInt(suitableEnemies.size()));
        return new Enemy(theX, theY, theWidth, theHeight, enemyTemplate);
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