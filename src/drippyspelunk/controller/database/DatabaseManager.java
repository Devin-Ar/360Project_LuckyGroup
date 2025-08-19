package drippyspelunk.controller.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;

/**
 * Manages SQLite database connections and character data operations
 *
 * @author David Norman
 * @version 1.2
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:res/userdata/database/gamedata.db";
    private static DatabaseManager myInstance;
    private Connection myConnection;

    private DatabaseManager() {
        try {
            // Create database directory if it doesn't exist
            java.io.File dbDir = new java.io.File("res/userdata/database");
            if (!dbDir.exists()) {
                dbDir.mkdirs();
            }

            myConnection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
            System.out.println("Database connection established successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
        }
    }

    public static synchronized DatabaseManager getMyInstance() {
        if (myInstance == null) {
            myInstance = new DatabaseManager();
        }
        return myInstance;
    }

    private void initializeDatabase() throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS Characters (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                characterType TEXT NOT NULL CHECK (characterType IN ('PLAYER', 'ENEMY')),
                characterClass TEXT NOT NULL,
                baseHP INTEGER NOT NULL,
                baseAttackSpeed INTEGER NOT NULL,
                baseChanceToHit REAL NOT NULL,
                baseMinDamage INTEGER NOT NULL,
                baseMaxDamage INTEGER NOT NULL,
                moveSpeed INTEGER NOT NULL,
                visionStat INTEGER NOT NULL,
                level INTEGER NOT NULL DEFAULT 1,
                preferredBiome INTEGER DEFAULT 0
            )
            """;

        try (Statement stmt = myConnection.createStatement()) {
            stmt.execute(createTableSQL);
            populateDefaultData();
        }
    }

    private void populateDefaultData() throws SQLException {
        // Check if data already exists
        String checkSQL = "SELECT COUNT(*) FROM Characters";
        try (Statement stmt = myConnection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSQL)) {

            if (rs.getInt(1) > 0) {
                System.out.println("Character data already exists in database.");
                return;
            }
        }

        String insertSQL = """
            INSERT INTO Characters (name, characterType, characterClass, baseHP, baseAttackSpeed, 
                                  baseChanceToHit, baseMinDamage, baseMaxDamage, moveSpeed, visionStat, level, preferredBiome) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement pstmt = myConnection.prepareStatement(insertSQL)) {
            // Insert Enemy data with biome preferences
            // Biome 1: Basic enemies (Skeletons)
            insertCharacter(pstmt, "Skeleton Warrior", "ENEMY", "Skeleton", 60, 4, 0.65, 8, 15, 2, 5, 1, 1);

            // Biome 2: Goblins
            insertCharacter(pstmt, "Goblin Scout", "ENEMY", "Goblin", 40, 5, 0.75, 5, 12, 3, 7, 1, 2);

            // Biome 3: Orcs
            insertCharacter(pstmt, "Orc Brute", "ENEMY", "Orc", 120, 2, 0.60, 15, 25, 1, 4, 1, 3);

            // Biome 4: Deeper cave enemies (More Orcs)
            insertCharacter(pstmt, "Orc Berserker", "ENEMY", "Orc", 100, 3, 0.70, 12, 22, 2, 4, 1, 4);

            // Biome 5: End-game/Dragon lairs (Dragons)
            insertCharacter(pstmt, "Ancient Dragon", "ENEMY", "Dragon", 200, 1, 0.80, 15, 40, 1, 10, 5, 5);

            // Insert Player class templates (no biome preference)
            insertCharacter(pstmt, "Shadow Thief", "PLAYER", "Thief", 80, 8, 0.90, 15, 30, 4, 2, 1, 0);
            insertCharacter(pstmt, "Noble Hero", "PLAYER", "Hero", 150, 3, 0.75, 25, 40, 3, 1, 1, 0);
            insertCharacter(pstmt, "Battle Warrior", "PLAYER", "Warrior", 120, 1, 0.70, 35, 50, 3, 1, 1, 0);
            insertCharacter(pstmt, "Holy Priestess", "PLAYER", "Priestess", 100, 3, 0.80, 20, 30, 3, 3, 1, 0);

            System.out.println("Default character data populated successfully.");
        }
    }

    private void insertCharacter(PreparedStatement thePSTMT, String theName, String theType, String theCharClass,
                                 int theHP, int theAttackSpeed, double theHitChance, int theMinDmg, int theMaxDmg,
                                 int theMoveSpeed, int theVision, int theLevel, int thePreferredBiome) throws SQLException {
        thePSTMT.setString(1, theName);
        thePSTMT.setString(2, theType);
        thePSTMT.setString(3, theCharClass);
        thePSTMT.setInt(4, theHP);
        thePSTMT.setInt(5, theAttackSpeed);
        thePSTMT.setDouble(6, theHitChance);
        thePSTMT.setInt(7, theMinDmg);
        thePSTMT.setInt(8, theMaxDmg);
        thePSTMT.setInt(9, theMoveSpeed);
        thePSTMT.setInt(10, theVision);
        thePSTMT.setInt(11, theLevel);
        thePSTMT.setInt(12, thePreferredBiome);
        thePSTMT.executeUpdate();
    }

    public Character getCharacterByName(String theName) {
        String sql = "SELECT * FROM Characters WHERE name = ?";
        try (PreparedStatement pstmt = myConnection.prepareStatement(sql)) {
            pstmt.setString(1, theName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving character: " + e.getMessage());
        }
        return null;
    }

    public List<Character> getCharactersByType(Character.CharacterType theType) {
        List<Character> characters = new ArrayList<>();
        String sql = "SELECT * FROM Characters WHERE characterType = ?";

        try (PreparedStatement pstmt = myConnection.prepareStatement(sql)) {
            pstmt.setString(1, theType.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                characters.add(createCharacterFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving characters by type: " + e.getMessage());
        }
        return characters;
    }

    public List<Character> getCharactersByClass(String theCharacterClass) {
        List<Character> characters = new ArrayList<>();
        String sql = "SELECT * FROM Characters WHERE characterClass = ?";

        try (PreparedStatement pstmt = myConnection.prepareStatement(sql)) {
            pstmt.setString(1, theCharacterClass);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                characters.add(createCharacterFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving characters by class: " + e.getMessage());
        }
        return characters;
    }

    public Character getRandomEnemy() {
        String sql = "SELECT * FROM Characters WHERE characterType = 'ENEMY' ORDER BY RANDOM() LIMIT 1";
        try (Statement stmt = myConnection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving random enemy: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets a random enemy for the specified biome.
     * Biome 1: All enemies except dragons
     * Biome 2: Goblins
     * Biome 3: Skeletons
     * Biome 4: Orcs
     * Biome 5: Dragons
     */
    public Character getRandomEnemyForBiome(int theBiome) {
        return switch (theBiome) {
            case 1 -> getRandomNonDragonEnemy();
            case 2, 3, 4 -> getRandomEnemyByPreference(theBiome);
            case 5 -> getRandomDragonEnemy();
            default -> null;
        };
    }

    /**
     * Gets a random non-dragon enemy (for starting area and cross-biome spawning)
     */
    private Character getRandomNonDragonEnemy() {
        String sql = "SELECT * FROM Characters WHERE characterType = 'ENEMY' AND characterClass != 'Dragon' ORDER BY RANDOM() LIMIT 1";
        try (Statement stmt = myConnection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving non-dragon enemy: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets a random dragon enemy (for dragon territory only)
     */
    private Character getRandomDragonEnemy() {
        String sql = "SELECT * FROM Characters WHERE characterType = 'ENEMY' AND characterClass = 'Dragon' ORDER BY RANDOM() LIMIT 1";
        try (Statement stmt = myConnection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving dragon enemy: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets a random enemy by biome preference (for specific biome spawning)
     */
    private Character getRandomEnemyByPreference(int theBiome) {
        String enemyClass = switch (theBiome) {
            case 2 -> "Goblin";
            case 3 -> "Skeleton";
            case 4 -> "Orc";
            default -> null;
        };

        if (enemyClass != null) {
            String sql = "SELECT * FROM Characters WHERE characterType = 'ENEMY' AND characterClass = ? ORDER BY RANDOM() LIMIT 1";
            try (PreparedStatement pstmt = myConnection.prepareStatement(sql)) {
                pstmt.setString(1, enemyClass);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return createCharacterFromResultSet(rs);
                }
            } catch (SQLException e) {
                System.err.println("Error retrieving enemy by class preference: " + e.getMessage());
            }
        }

        // Fallback to any non-dragon enemy
        return getRandomNonDragonEnemy();
    }

    private Character createCharacterFromResultSet(ResultSet theResultSet) throws SQLException {
        Character character = new Character();
        character.setId(theResultSet.getInt("id"));
        character.setMyName(theResultSet.getString("name"));
        character.setCharacterType(Character.CharacterType.valueOf(theResultSet.getString("characterType")));
        character.setCharacterClass(theResultSet.getString("characterClass"));
        character.setBaseHP(theResultSet.getInt("baseHP"));
        character.setBaseAttackSpeed(theResultSet.getInt("baseAttackSpeed"));
        character.setBaseChanceToHit(theResultSet.getDouble("baseChanceToHit"));
        character.setBaseMinDamage(theResultSet.getInt("baseMinDamage"));
        character.setBaseMaxDamage(theResultSet.getInt("baseMaxDamage"));
        character.setMoveSpeed(theResultSet.getInt("moveSpeed"));
        character.setVisionStat(theResultSet.getInt("visionStat"));
        character.setLevel(theResultSet.getInt("level"));

        // Handle the new preferredBiome column (may not exist in older databases)
        try {
            character.setPreferredBiome(theResultSet.getInt("preferredBiome"));
        } catch (SQLException e) {
            // Column doesn't exist in older database, default to 0
            character.setPreferredBiome(0);
        }

        return character;
    }

    public void closeConnection() {
        try {
            if (myConnection != null && !myConnection.isClosed()) {
                myConnection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}