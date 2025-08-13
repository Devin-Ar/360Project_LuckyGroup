package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.dungeon.entity.dungeoncharacter.Character;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.controller.database.DatabaseManager;

/**
 * Dungeon Enemies object with database integration.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @author Mark Malyshev
 * @version 1.6
 */
public class Enemy extends GameObject {

    private final int MAX_TURNS_TO_TAKE_POISON = 5;
    private final String myName;
    private final int mySpeed;
    private final Character myCharacterData; // Database character template

    // Combat-related fields (now based on database stats)
    private int myHealth;
    private int myMaxHealth;
    private int myMinDamage;
    private int myMaxDamage;
    private double myHitChance;
    private boolean myIsPoisoned;
    private int myPoisonTurnCounter;

    public enum EnemyState {
        STANDING_NORTH,
        STANDING_EAST,
        STANDING_SOUTH,
        STANDING_WEST,
        WALKING_NORTH,
        WALKING_EAST,
        WALKING_SOUTH,
        WALKING_WEST
    }

    private EnemyState myCurrentState;

    /**
     * Constructor using character name from database
     */
    public Enemy(int theX, int theY, int theWidth, int theHeight, String theName) {
        super(theX, theY, theWidth, theHeight);

        myName = theName;
        myIsPoisoned = false;
        myPoisonTurnCounter = 0;

        // Load character data from database
        DatabaseManager dbManager = DatabaseManager.getMyInstance();
        myCharacterData = dbManager.getCharacterByName(theName);

        if (myCharacterData != null) {
            // Initialize stats from database
            myMaxHealth = myCharacterData.getBaseHP();
            myHealth = myMaxHealth;
            mySpeed = myCharacterData.getMoveSpeed();
            myMinDamage = myCharacterData.getBaseMinDamage();
            myMaxDamage = myCharacterData.getBaseMaxDamage();
            myHitChance = myCharacterData.getBaseChanceToHit();
        } else {
            // Fallback to default values if character not found in database
            System.err.println("Warning: Character '" + theName + "' not found in database. Using defaults.");
            myMaxHealth = 100;
            myHealth = myMaxHealth;
            mySpeed = 2;
            myMinDamage = 10;
            myMaxDamage = 20;
            myHitChance = 0.7;
        }
        myCurrentState = EnemyState.STANDING_SOUTH;
    }

    /**
     * Constructor for creating enemy from database Character object
     */
    public Enemy(int theX, int theY, int theWidth, int theHeight, Character theCharacterData) {
        super(theX, theY, theWidth, theHeight);

        myCharacterData = theCharacterData;
        myName = theCharacterData.getMyName();
        myMaxHealth = theCharacterData.getBaseHP();
        myHealth = myMaxHealth;
        mySpeed = theCharacterData.getMoveSpeed();
        myMinDamage = theCharacterData.getBaseMinDamage();
        myMaxDamage = theCharacterData.getBaseMaxDamage();
        myHitChance = theCharacterData.getBaseChanceToHit();

        myCurrentState = EnemyState.STANDING_SOUTH;
    }

    /**
     * Factory method to create a random enemy from database
     */
    public static Enemy createRandomEnemy(int theX, int theY, int theWidth, int theHeight) {
        DatabaseManager dbManager = DatabaseManager.getMyInstance();
        Character randomEnemyData = dbManager.getRandomEnemy();

        if (randomEnemyData != null) {
            return new Enemy(theX, theY, theWidth, theHeight, randomEnemyData);
        } else {
            // Fallback to default enemy if database fails
            return new Enemy(theX, theY, theWidth, theHeight, "Skeleton Warrior");
        }
    }

    public String getName() {
        return myName;
    }

    public String getCharacterClass() {
        return myCharacterData != null ? myCharacterData.getCharacterClass().toLowerCase() : "unknown";
    }

    public int getLevel() {
        return myCharacterData != null ? myCharacterData.getLevel() : 1;
    }

    public int getVisionRange() {
        return myCharacterData != null ? myCharacterData.getVisionStat() : 5;
    }

    // Combat-related methods
    public int getHealth() {
        return myHealth;
    }

    public int getMaxHealth() {
        return myMaxHealth;
    }

    public void setHealth(int theHealth) {
        myHealth = Math.max(0, Math.min(theHealth, myMaxHealth));
    }

    public void takeDamage(int theDamage) {
        setHealth(myHealth - theDamage);
    }

    public void heal(int theHealAmount) {
        setHealth(myHealth + theHealAmount);
    }

    public boolean isAlive() {
        return myHealth > 0;
    }

    public void setMaxHealth(int theMaxHealth) {
        myMaxHealth = theMaxHealth;
        if (myHealth > myMaxHealth) myHealth = myMaxHealth;
    }

    // New methods for database-driven combat
    public int getMinDamage() {
        return myMinDamage;
    }

    public int getMaxDamage() {
        return myMaxDamage;
    }

    public double getHitChance() {
        return myHitChance;
    }

    public int getAttackSpeed() {
        return myCharacterData != null ? myCharacterData.getBaseAttackSpeed() : 3;
    }

    public int getSpeed() {
        return mySpeed;
    }

    @Override
    public void update() {
        // This method is now empty as movement logic is handled externally.
    }

    public EnemyState getCurrentState() {
        return myCurrentState;
    }

    public void setCurrentState(EnemyState theState) {
        myCurrentState = theState;
    }

    public boolean isPoisoned() {
        myPoisonTurnCounter++;
        if (myPoisonTurnCounter > MAX_TURNS_TO_TAKE_POISON) {
            setPoisoned(false);
            myPoisonTurnCounter = 0;
        }
        return myIsPoisoned;
    }

    public void setPoisoned(boolean poison) {
        myIsPoisoned = poison;
    }

    @Override
    public String toString() {
        return String.format("Enemy{name='%s', class='%s', level=%d, hp=%d/%d}",
                myName, getCharacterClass(), getLevel(), myHealth, myMaxHealth);
    }
}