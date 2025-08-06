package drippyspelunk.model.database;

import drippyspelunk.model.database.Character;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages SQLite database connections and character data operations
 *
 * @author David Norman
 * @version 1.0
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:res/userdata/database/gamedata.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            // Create database directory if it doesn't exist
            java.io.File dbDir = new java.io.File("res/userdata/database");
            if (!dbDir.exists()) {
                dbDir.mkdirs();
            }

            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
            System.out.println("Database connection established successfully.");
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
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
                level INTEGER NOT NULL DEFAULT 1
            )
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
            populateDefaultData();
        }
    }

    private void populateDefaultData() throws SQLException {
        // Check if data already exists
        String checkSQL = "SELECT COUNT(*) FROM Characters";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSQL)) {

            if (rs.getInt(1) > 0) {
                System.out.println("Character data already exists in database.");
                return;
            }
        }

        String insertSQL = """
            INSERT INTO Characters (name, characterType, characterClass, baseHP, baseAttackSpeed, 
                                  baseChanceToHit, baseMinDamage, baseMaxDamage, moveSpeed, visionStat, level) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)) {
            // Insert Enemy data
            insertCharacter(pstmt, "Skeleton Warrior", "ENEMY", "Skeleton", 60, 3, 0.65, 8, 15, 2, 5, 1);
            insertCharacter(pstmt, "Goblin Scout", "ENEMY", "Goblin", 40, 5, 0.75, 5, 12, 3, 7, 1);
            insertCharacter(pstmt, "Orc Brute", "ENEMY", "Orc", 120, 2, 0.60, 15, 25, 1, 4, 1);
            insertCharacter(pstmt, "Ancient Dragon", "ENEMY", "Dragon", 200, 1, 0.80, 30, 50, 1, 10, 5);

            // Insert Player class templates
            insertCharacter(pstmt, "Shadow Thief", "PLAYER", "Thief", 80, 8, 0.85, 8, 16, 4, 6, 1);
            insertCharacter(pstmt, "Noble Hero", "PLAYER", "Hero", 150, 4, 0.75, 12, 20, 3, 7, 1);
            insertCharacter(pstmt, "Battle Warrior", "PLAYER", "Warrior", 120, 2, 0.70, 18, 28, 3, 5, 1);
            insertCharacter(pstmt, "Holy Priestess", "PLAYER", "Priestess", 100, 4, 0.80, 10, 18, 3, 10, 1);

            System.out.println("Default character data populated successfully.");
        }
    }

    private void insertCharacter(PreparedStatement pstmt, String name, String type, String charClass,
                                 int hp, int attackSpeed, double hitChance, int minDmg, int maxDmg,
                                 int moveSpeed, int vision, int level) throws SQLException {
        pstmt.setString(1, name);
        pstmt.setString(2, type);
        pstmt.setString(3, charClass);
        pstmt.setInt(4, hp);
        pstmt.setInt(5, attackSpeed);
        pstmt.setDouble(6, hitChance);
        pstmt.setInt(7, minDmg);
        pstmt.setInt(8, maxDmg);
        pstmt.setInt(9, moveSpeed);
        pstmt.setInt(10, vision);
        pstmt.setInt(11, level);
        pstmt.executeUpdate();
    }

    public Character getCharacterByName(String name) {
        String sql = "SELECT * FROM Characters WHERE name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving character: " + e.getMessage());
        }
        return null;
    }

    public List<Character> getCharactersByType(Character.CharacterType type) {
        List<Character> characters = new ArrayList<>();
        String sql = "SELECT * FROM Characters WHERE characterType = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type.toString());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                characters.add(createCharacterFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving characters by type: " + e.getMessage());
        }
        return characters;
    }

    public List<Character> getCharactersByClass(String characterClass) {
        List<Character> characters = new ArrayList<>();
        String sql = "SELECT * FROM Characters WHERE characterClass = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, characterClass);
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
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return createCharacterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving random enemy: " + e.getMessage());
        }
        return null;
    }

    private Character createCharacterFromResultSet(ResultSet rs) throws SQLException {
        Character character = new Character();
        character.setId(rs.getInt("id"));
        character.setName(rs.getString("name"));
        character.setCharacterType(Character.CharacterType.valueOf(rs.getString("characterType")));
        character.setCharacterClass(rs.getString("characterClass"));
        character.setBaseHP(rs.getInt("baseHP"));
        character.setBaseAttackSpeed(rs.getInt("baseAttackSpeed"));
        character.setBaseChanceToHit(rs.getDouble("baseChanceToHit"));
        character.setBaseMinDamage(rs.getInt("baseMinDamage"));
        character.setBaseMaxDamage(rs.getInt("baseMaxDamage"));
        character.setMoveSpeed(rs.getInt("moveSpeed"));
        character.setVisionStat(rs.getInt("visionStat"));
        character.setLevel(rs.getInt("level"));
        return character;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}