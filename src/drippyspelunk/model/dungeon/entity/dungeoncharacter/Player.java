package drippyspelunk.model.dungeon.entity.dungeoncharacter;

import drippyspelunk.model.dungeon.entity.GameObject;
import drippyspelunk.controller.database.DatabaseManager;

/**
 * Dungeon Player Object with database integration for character classes.
 *
 * @author Devin Arroyo
 * @author David Norman
 * @version 1.11
 */
public class Player extends GameObject {

    private boolean myMovingLeft, myMovingRight, myMovingUp, myMovingDown;
    private int mySpeed;
    private int myVision;
    private final int PLAYER_WIDTH = 32, PLAYER_HEIGHT = 32;

    public enum PlayerState {
        STANDING_NORTH,
        STANDING_EAST,
        STANDING_SOUTH,
        STANDING_WEST,
        WALKING_NORTH,
        WALKING_EAST,
        WALKING_SOUTH,
        WALKING_WEST,
        IDLE_1,
        IDLE_2
    }

    private PlayerState myCurrentState;
    private int myLastDirection;
    public static final int NORTH = 0, SOUTH = 1, EAST = 2, WEST = 3;

    // Combat-related fields (now can be based on database stats)
    private int myHealth;
    private int myMaxHealth;
    private Character myCharacterData; // Database character template (not final)
    private int myLevel;
    private int myExperience;
    private String myCharacterClass;

    private int myBaseMoveSpeed;
    private boolean mySpeedBoostActive;
    private int mySpeedBoostTickCounter;
    private boolean mySlowed;
    private int mySlowTickCounter;

    private boolean myPoisoned;
    private int myPoisonedTickCounter;

    private int myBaseVision;
    private boolean myVisionBoostActive;
    private int myVisionBoostTickCounter;
    private boolean myBlinded;
    private int myBlindTickCounter;

    /**
     * Default constructor - creates basic player
     */
    public Player(int theX, int theY) {
        super(theX, theY, 32, 32);
        initializeMovement();
        initializeDefaultStats();
        myCurrentState = PlayerState.STANDING_SOUTH; // Default state
    }

    /**
     * Constructor with character class selection from database
     */
    public Player(int theX, int theY, String theCharacterClassName) {
        super(theX, theY, 32, 32);
        initializeMovement();
        myCurrentState = PlayerState.STANDING_SOUTH;

        // Load character data from database if specified
        if (theCharacterClassName != null) {
            DatabaseManager dbManager = DatabaseManager.getMyInstance();
            myCharacterData = dbManager.getCharacterByName(theCharacterClassName);

            if (myCharacterData != null) {
                initializeFromDatabase();
                System.out.println("Created " + myCharacterData.getMyName() + " with " + myMaxHealth + " HP");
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
        myLastDirection = SOUTH;
    }

    private void initializeFromDatabase() {
        myMaxHealth = myCharacterData.getBaseHP();
        myHealth = myMaxHealth;
        mySpeed = myCharacterData.getMoveSpeed();
        myBaseMoveSpeed = mySpeed;
        myVision = myCharacterData.getVisionStat();
        myBaseVision = myVision;
        myLevel = myCharacterData.getLevel();
        myCharacterClass = myCharacterData.getCharacterClass();
        myExperience = 0;
    }

    private void initializeDefaultStats() {
        myCharacterData = null;
        myMaxHealth = 100;
        myHealth = myMaxHealth;
        mySpeed = 3;
        myBaseMoveSpeed = mySpeed;
        myVision = 6;
        myBaseVision = myVision;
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

    // Removed the update() method as movement is now handled in DungeonCrawlerLogic
    @Override
    public void update() {
        // This method is now empty as movement logic is handled externally.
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

    // Movement getters for DungeonCrawlerLogic to use
    public boolean isMovingLeft() { return myMovingLeft; }
    public boolean isMovingRight() { return myMovingRight; }
    public boolean isMovingUp() { return myMovingUp; }
    public boolean isMovingDown() { return myMovingDown; }
    public boolean isMoving() { return myMovingLeft || myMovingRight || myMovingUp || myMovingDown; }

    public void setCurrentState(PlayerState theState) {
        myCurrentState = theState;
    }

    public PlayerState getCurrentState() {
        return myCurrentState;
    }

    public void setLastDirection(int theDirection) {
        myLastDirection = theDirection;
    }

    public int getLastDirection() {
        return myLastDirection;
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

    public int getMoveSpeed() {
        return mySpeed;
    }

    public void setSpeedBoost(boolean theActive, double theMultiplier, int theDuration) {
        if (theActive && !mySpeedBoostActive) {
            myBaseMoveSpeed = getMoveSpeed();
            setMoveSpeed((int) (myBaseMoveSpeed * theMultiplier));
        } else if (!theActive) {
            setMoveSpeed(myBaseMoveSpeed);
        }
        mySpeedBoostActive = theActive;
        mySpeedBoostTickCounter = theDuration;
    }

    public void tickSpeedBoost() {
        if (mySpeedBoostActive && mySpeedBoostTickCounter > 0) {
            mySpeedBoostTickCounter--;
            if (mySpeedBoostTickCounter == 0) {
                setSpeedBoost(false, 0, 0); // Deactivate boost and reset speed
            }
        }
    }

    public boolean isSpeedBoostActive() {
        return mySpeedBoostActive;
    }

    public void setSlowed(boolean theSlowed, int theDuration) {
        if (theSlowed && !mySlowed) {
            myBaseMoveSpeed = getMoveSpeed();
            setMoveSpeed((int) (myBaseMoveSpeed * 0.5));
        } else if (!theSlowed) {
            setMoveSpeed(myBaseMoveSpeed);
        }
        mySlowed = theSlowed;
        mySlowTickCounter = theDuration;
    }

    public void tickSlow() {
        if (mySlowed && mySlowTickCounter > 0) {
            mySlowTickCounter--;
            if (mySlowTickCounter == 0) {
                setSlowed(false, 0);
            }
        }
    }

    public boolean isSlowed() {
        return mySlowed;
    }

    public void setPoisoned(boolean thePoisoned, int theDuration) {
        myPoisoned = thePoisoned;
        myPoisonedTickCounter = theDuration;
    }

    public void tickPoisoned() {
        if (myPoisoned && myPoisonedTickCounter > 0) {
            myPoisonedTickCounter--;
            if(myPoisonedTickCounter % 100 >= 90)
            this.takeDamage(1);
            if (myPoisonedTickCounter == 0) {
                setSlowed(false, 0);
            }
        }
    }

    public boolean isPoisoned() {
        return myPoisoned;
    }


    public void setMoveSpeed(int theSpeed) {
        mySpeed = theSpeed;
    }

    public int getVisionRange() {
        return myVision;
    }

    public void setVisionBoost(boolean theActive, double theMultiplier, int theDuration) {
        if (theActive && !myVisionBoostActive) {
            myBaseVision = getVisionRange();
            setVisionRange((int) (myBaseVision * theMultiplier));
        } else if (!theActive) {
            setVisionRange(myBaseVision);
        }
        myVisionBoostActive = theActive;
        myVisionBoostTickCounter = theDuration;
    }



    public void tickVisionBoost() {
        if (myVisionBoostActive && myVisionBoostTickCounter > 0) {
            myVisionBoostTickCounter--;
            if (myVisionBoostTickCounter == 0) {
                setVisionBoost(false, 0, 0);
            }
        }
    }

    public boolean isVisionBoostActive() {
        return myVisionBoostActive;
    }

    public void setBlinded(boolean theBlinded, int theDuration) {
        if (theBlinded && !myBlinded) {
            myBaseVision = getVisionRange();
            setVisionRange((int) (myBaseVision * 0.5));
        } else if (!theBlinded) {
            setVisionRange(myBaseVision);
        }
        myBlinded = theBlinded;
        myBlindTickCounter = theDuration;
    }

    public void tickBlind() {
        if (myBlinded && myBlindTickCounter > 0) {
            myBlindTickCounter--;
            if (myBlindTickCounter == 0) {
                setBlinded(false, 0);
            }
        }
    }

    public boolean isBlinded() {
        return myBlinded;
    }

    public void setVisionRange(int theVision) {
        myVision = theVision;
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