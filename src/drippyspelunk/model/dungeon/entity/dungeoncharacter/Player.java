package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.model.database.Character;
import drippyspelunk.model.database.DatabaseManager;

/**
 * Dungeon Player Object with database integration for character classes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.4
 */
public class Player extends GameObject {

    /**
     * Represents Cosine at 45 degrees.
     */
    private static final double DIAGONAL_SPEED_FACTOR = 0.707;

    private boolean myMovingLeft;
    private boolean myMovingRight;
    private boolean myMovingUp;
    private boolean myMovingDown;
    private int speed;
    private final int PLAYER_WIDTH = 32;
    private final int PLAYER_HEIGHT = 32;

    // Combat-related fields (now can be based on database stats)
    private int myHealth;
    private int myMaxHealth;
    private Character myCharacterData; // Database character template (not final)
    private int myLevel;
    private int myExperience;
    private String myCharacterClass;

    /**
     * Default constructor - creates basic player
     */
    public Player(int theX, int theY) {
        super(theX, theY, 32, 32);
        initializeMovement();
        initializeDefaultStats();
    }

    /**
     * Constructor with character class selection from database
     */
    public Player(int theX, int theY, String theCharacterClassName) {
        super(theX, theY, 32, 32);
        initializeMovement();

        // Load character data from database if specified
        if (theCharacterClassName != null) {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            myCharacterData = dbManager.getCharacterByName(theCharacterClassName);

            if (myCharacterData != null) {
                initializeFromDatabase();
                System.out.println("Created " + myCharacterData.getName() + " with " + myMaxHealth + " HP");
            } else {
                System.err.println("Warning: Character class '" + theCharacterClassName + "' not found. Using defaults.");
                initializeDefaultStats();
            }
        } else {
            initializeDefaultStats();
        }
    }

    private void initializeMovement() {
        myMovingLeft = false;
        myMovingRight = false;
        myMovingUp = false;
        myMovingDown = false;
    }

    private void initializeFromDatabase() {
        myMaxHealth = myCharacterData.getBaseHP();
        myHealth = myMaxHealth;
        speed = myCharacterData.getMoveSpeed();
        myLevel = myCharacterData.getLevel();
        myCharacterClass = myCharacterData.getCharacterClass();
        myExperience = 0;
    }

    private void initializeDefaultStats() {
        myCharacterData = null;
        myMaxHealth = 100;
        myHealth = myMaxHealth;
        speed = 3;
        myLevel = 1;
        myCharacterClass = "Adventurer";
        myExperience = 0;
    }

    @Override
    public int getWidth() {
        return PLAYER_WIDTH;
    }

    @Override
    public int getHeight() {
        return PLAYER_HEIGHT;
    }

    @Override
    public void update() {
        if ((myMovingLeft || myMovingRight) && (myMovingUp || myMovingDown)) {
            int diagonalComponentSpeed = (int) (speed * DIAGONAL_SPEED_FACTOR);

            if (myMovingLeft) {
                myX -= diagonalComponentSpeed;
            } else {
                myX += diagonalComponentSpeed;
            }

            if (myMovingUp) {
                myY -= diagonalComponentSpeed;
            } else {
                myY += diagonalComponentSpeed;
            }
        } else {
            if (myMovingLeft) {
                myX -= speed;
            }
            if (myMovingRight) {
                myX += speed;
            }
            if (myMovingUp) {
                myY -= speed;
            }
            if (myMovingDown) {
                myY += speed;
            }
        }
    }

    // Movement setters
    public void setMovingLeft(boolean theMovingLeft) {
        myMovingLeft = theMovingLeft;
    }

    public void setMovingRight(boolean theMovingRight) {
        myMovingRight = theMovingRight;
    }

    public void setMovingUp(boolean theMovingUp) {
        myMovingUp = theMovingUp;
    }

    public void setMovingDown(boolean theMovingDown) {
        myMovingDown = theMovingDown;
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

    // New database-driven methods
    public String getCharacterClass() {
        return myCharacterClass;
    }

    public int getLevel() {
        return myLevel;
    }

    public int getExperience() {
        return myExperience;
    }

    public void addExperience(int theExperience) {
        myExperience += theExperience;
        checkLevelUp();
    }

    private void checkLevelUp() {
        int experienceNeeded = myLevel * 100; // Simple formula: level * 100 XP needed
        if (myExperience >= experienceNeeded) {
            myLevel++;
            myExperience -= experienceNeeded;

            // Level up bonuses (simple progression)
            int healthIncrease = 10 + (myLevel * 2);
            myMaxHealth += healthIncrease;
            myHealth = myMaxHealth; // Full heal on level up

            System.out.println("Level up! Now level " + myLevel + " with " + myMaxHealth + " max HP");
        }
    }

    public int getBaseMinDamage() {
        return myCharacterData != null ? myCharacterData.getBaseMinDamage() : 5;
    }

    public int getBaseMaxDamage() {
        return myCharacterData != null ? myCharacterData.getBaseMaxDamage() : 10;
    }

    public double getBaseHitChance() {
        return myCharacterData != null ? myCharacterData.getBaseChanceToHit() : 0.75;
    }

    public int getAttackSpeed() {
        return myCharacterData != null ? myCharacterData.getBaseAttackSpeed() : 4;
    }

    public int getVisionRange() {
        return myCharacterData != null ? myCharacterData.getVisionStat() : 6;
    }

    public int getMoveSpeed() {
        return speed;
    }

    /**
     * Factory method to create player with class selection
     */
    public static Player createWithClass(int theX, int theY, String theClassName) {
        return new Player(theX, theY, theClassName);
    }

    /**
     * Factory method to create player from Character data object
     */
    public static Player createFromCharacterData(int theX, int theY, Character theCharacterData) {
        Player player = new Player(theX, theY);
        if (theCharacterData != null) {
            player.myCharacterData = theCharacterData;
            player.initializeFromDatabase();
        }
        return player;
    }

    @Override
    public String toString() {
        return String.format("Player{class='%s', level=%d, hp=%d/%d, xp=%d}",
                myCharacterClass, myLevel, myHealth, myMaxHealth, myExperience);
    }
}