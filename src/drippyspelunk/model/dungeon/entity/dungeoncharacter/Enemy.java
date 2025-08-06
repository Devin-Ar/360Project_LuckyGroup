package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.database.Character;
import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.database.DatabaseManager;

/**
 * Dungeon Enemies object with database integration.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.2
 */
public class Enemy extends GameObject {

    private final String myName;
    private final int mySpeed;
    private final Character myCharacterData; // Database character template

    // Combat-related fields (now based on database stats)
    private int myHealth;
    private int myMaxHealth;
    private int myMinDamage;
    private int myMaxDamage;
    private double myHitChance;

    /**
     * Constructor using character name from database
     */
    public Enemy(int theX, int theY, int theWidth, int theHeight, String theName) {
        super(theX, theY, theWidth, theHeight);

        myName = theName;

        // Load character data from database
        DatabaseManager dbManager = DatabaseManager.getInstance();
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
    }

    /**
     * Constructor for creating enemy from database Character object
     */
    public Enemy(int theX, int theY, int theWidth, int theHeight, Character theCharacterData) {
        super(theX, theY, theWidth, theHeight);

        myCharacterData = theCharacterData;
        myName = theCharacterData.getName();
        myMaxHealth = theCharacterData.getBaseHP();
        myHealth = myMaxHealth;
        mySpeed = theCharacterData.getMoveSpeed();
        myMinDamage = theCharacterData.getBaseMinDamage();
        myMaxDamage = theCharacterData.getBaseMaxDamage();
        myHitChance = theCharacterData.getBaseChanceToHit();
    }

    /**
     * Factory method to create a random enemy from database
     */
    public static Enemy createRandomEnemy(int theX, int theY, int theWidth, int theHeight) {
        DatabaseManager dbManager = DatabaseManager.getInstance();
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
        return myCharacterData != null ? myCharacterData.getCharacterClass() : "Unknown";
    }

    public int getLevel() {
        return myCharacterData != null ? myCharacterData.getLevel() : 1;
    }

    public int getVisionRange() {
        return myCharacterData != null ? myCharacterData.getVisionStat() : 5;
    }

    public void update2(int thePlayerX, int thePlayerY) {
        double radianAngle = Math.atan2(thePlayerY - this.myY, thePlayerX - this.myX);
        int newX = (int) Math.floor(Math.cos(radianAngle) * this.mySpeed + this.myX);
        int newY = (int) Math.floor(Math.sin(radianAngle) * this.mySpeed + this.myY);
        this.setX(newX);
        this.setY(newY);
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

    @Override
    public void update() {
        // Basic update implementation
    }

    @Override
    public String toString() {
        return String.format("Enemy{name='%s', class='%s', level=%d, hp=%d/%d}",
                myName, getCharacterClass(), getLevel(), myHealth, myMaxHealth);
    }
}